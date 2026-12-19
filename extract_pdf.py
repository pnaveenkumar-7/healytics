from pypdf import PdfReader

pdf_path = r"C:\Users\navee\Downloads\HEALYTICS DOCUMENT_20261028_125956_0000.pdf"
out_path = r"C:\Users\navee\OneDrive\Desktop\projects\Healytrix\extracted_pdf_text.txt"

reader = PdfReader(pdf_path)
print(f"Total Pages: {len(reader.pages)}")

with open(out_path, "w", encoding="utf-8") as f:
    for idx, page in enumerate(reader.pages):
        text = page.extract_text()
        f.write(f"\n--- PAGE {idx+1} ---\n")
        f.write(text or "[No text]")

print("Extraction complete!")
