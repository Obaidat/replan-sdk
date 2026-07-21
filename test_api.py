import requests, json
url = 'http://localhost:8000/extract-and-validate'
files = {
    'id_card_front': open('./mock_data/id_card_front.png', 'rb'),
    'id_card_back': open('./mock_data/id_card_back.png', 'rb'),
    'salary_statement': open('./mock_data/test_case_1_pass.pdf', 'rb'),
}
data = {'metadata_json': '{\"user_id\": 1, \"project_name\": \"test_1\"}'}
response = requests.post(url, files=files, data=data)
print(json.dumps(response.json(), indent=2))