from flask import Flask, request, jsonify
from transformers import pipeline

app = Flask(__name__)

# Tải mô hình PhoBERT Sentiment Analysis
# Mô hình: https://huggingface.co/wonrax/phobert-base-vietnamese-sentiment
print("Đang tải mô hình...")
sentiment_analysis = pipeline("sentiment-analysis", model="wonrax/phobert-base-vietnamese-sentiment")

@app.route('/predict', methods=['POST'])
def predict():
    data = request.json
    if not data or 'text' not in data:
        return jsonify({'error': 'No text provided'}), 400

    text = data['text']

    # Thực hiện dự đoán
    results = sentiment_analysis(text)

    # Kết quả trả về từ pipeline thường là [{'label': 'POS', 'score': 0.99}]
    prediction = results[0]

    return jsonify({
        'sentiment': prediction['label'],
        'confidence': prediction['score'],
        'text': text
    })

if __name__ == '__main__':
    # Chạy server ở port 5000, host 0.0.0.0 để có thể truy cập từ emulator
    app.run(host='0.0.0.0', port=5000, debug=True)
