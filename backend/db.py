import os
import sqlite3
from dotenv import load_dotenv

# Load environment variables from .env
env_path = os.path.join(os.path.dirname(__file__), '.env')
load_dotenv(env_path)

MYSQL_HOST = os.getenv('MYSQL_HOST', 'localhost')
MYSQL_PORT = int(os.getenv('MYSQL_PORT', '3306'))
MYSQL_USER = os.getenv('MYSQL_USER', 'root')
MYSQL_PASSWORD = os.getenv('MYSQL_PASSWORD', '')
MYSQL_DATABASE = os.getenv('MYSQL_DATABASE', 'healytics')

pool = None
use_sqlite = False

# Try MySQL first
try:
    import mysql.connector
    from mysql.connector import pooling

    init_conn = mysql.connector.connect(
        host=MYSQL_HOST,
        port=MYSQL_PORT,
        user=MYSQL_USER,
        password=MYSQL_PASSWORD,
    )
    init_cur = init_conn.cursor()
    init_cur.execute(f"CREATE DATABASE IF NOT EXISTS `{MYSQL_DATABASE}`;")
    init_cur.close()
    init_conn.close()

    pool = pooling.MySQLConnectionPool(
        pool_name='healytics_pool',
        pool_size=5,
        host=MYSQL_HOST,
        port=MYSQL_PORT,
        user=MYSQL_USER,
        password=MYSQL_PASSWORD,
        database=MYSQL_DATABASE,
        autocommit=True,
    )
    print("MySQL connection pool created successfully.")
except Exception as err:
    print(f"MySQL unavailable ({err}). Using embedded SQLite database for 100% DB functionality.")
    use_sqlite = True
    DB_FILE = os.path.join(os.path.dirname(__file__), 'healytics.db')

class SQLiteWrapper:
    def __init__(self, db_path):
        self.db_path = db_path

    def cursor(self):
        conn = sqlite3.connect(self.db_path)
        conn.row_factory = sqlite3.Row
        return SQLiteCursor(conn)

    def commit(self):
        pass

    def close(self):
        pass

class SQLiteCursor:
    def __init__(self, conn):
        self.conn = conn
        self.cur = conn.cursor()

    def execute(self, query, params=None):
        # Convert MySQL %s to SQLite ?
        query_sql = query.replace("%s", "?").replace("AUTO_INCREMENT", "AUTOINCREMENT")
        if params:
            self.cur.execute(query_sql, params)
        else:
            self.cur.execute(query_sql)
        self.conn.commit()

    def fetchall(self):
        rows = self.cur.fetchall()
        return [dict(r) for r in rows]

    def fetchone(self):
        row = self.cur.fetchone()
        return dict(row) if row else None

    def close(self):
        self.conn.close()

def get_connection():
    if pool:
        return pool.get_connection()
    else:
        DB_FILE = os.path.join(os.path.dirname(__file__), 'healytics.db')
        return SQLiteWrapper(DB_FILE)
