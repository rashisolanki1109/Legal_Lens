#!/usr/bin/env python3
"""
create_document_chunks.py

Extract text from a PDF, split into chunks, compute embeddings using
SentenceTransformer ('all-MiniLM-L6-v2') and write `document_chunks.json`
compatible with the Android app's `FAISSHelper`.

Usage (from project root):
  python3 app/scripts/create_document_chunks.py \
    --pdf "bhartiya nyay sanhita.pdf" \
    --out app/src/main/assets/document_chunks.json

Requirements:
  pip install -r app/scripts/requirements.txt

"""
import json
import argparse
import os
from typing import List

import PyPDF2
from sentence_transformers import SentenceTransformer


def extract_pages(pdf_path: str) -> List[str]:
    reader = PyPDF2.PdfReader(pdf_path)
    pages = []
    for p in reader.pages:
        text = p.extract_text() or ""
        pages.append(text)
    return pages


def chunk_text(text: str, max_chars: int = 800) -> List[str]:
    # Simple chunking by sentences/characters
    if len(text) <= max_chars:
        return [text]
    chunks = []
    start = 0
    while start < len(text):
        end = min(start + max_chars, len(text))
        # try to cut at a newline or space
        if end < len(text):
            split = text.rfind('\n', start, end)
            if split == -1:
                split = text.rfind(' ', start, end)
            if split == -1 or split <= start:
                split = end
        else:
            split = end
        chunks.append(text[start:split].strip())
        start = split
    return chunks


def create_chunks_from_pdf(pdf_path: str, model_name: str = 'all-MiniLM-L6-v2'):
    pages = extract_pages(pdf_path)
    model = SentenceTransformer(model_name)

    document_chunks = []

    for page_idx, page_text in enumerate(pages):
        if not page_text.strip():
            continue
        page_chunks = chunk_text(page_text, max_chars=800)
        for chunk in page_chunks:
            emb = model.encode(chunk)
            document_chunks.append({
                'text': chunk,
                'section': f'Page {page_idx+1}',
                'pageNumber': page_idx+1,
                'embedding': [float(x) for x in emb.tolist()]
            })

    return document_chunks


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--pdf', required=True, help='Path to PDF')
    parser.add_argument('--out', required=True, help='Output JSON path')
    parser.add_argument('--model', default='all-MiniLM-L6-v2')
    args = parser.parse_args()

    chunks = create_chunks_from_pdf(args.pdf, model_name=args.model)
    os.makedirs(os.path.dirname(args.out), exist_ok=True)
    with open(args.out, 'w', encoding='utf-8') as f:
        json.dump(chunks, f, ensure_ascii=False, indent=2)
    print(f'Wrote {len(chunks)} chunks to {args.out}')


if __name__ == '__main__':
    main()
