# preprocess_for_android.py
import json
import PyPDF2
from sentence_transformers import SentenceTransformer
import pickle

def create_chunks_json():
    """Convert FAISS index to JSON format for Android"""

    # Load your existing FAISS index
    with open('index.pkl', 'rb') as f:
        chunks = pickle.load(f)

    # Load embedding model
    model = SentenceTransformer('sentence-transformers/all-MiniLM-L6-v2')

    # Generate embeddings
    document_chunks = []

    for i, chunk in enumerate(chunks):
        embedding = model.encode(chunk['text'])

        document_chunks.append({
            'text': chunk['text'],
            'section': chunk.get('section', f'Section {i+1}'),
            'pageNumber': chunk.get('page', i),
            'embedding': embedding.tolist()
        })

    # Save to JSON
    with open('document_chunks.json', 'w', encoding='utf-8') as f:
        json.dump(document_chunks, f, ensure_ascii=False, indent=2)

    print(f"Created document_chunks.json with {len(document_chunks)} chunks")

if __name__ == "__main__":
    create_chunks_json()