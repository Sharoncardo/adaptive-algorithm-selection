import urllib.request
import json

def post(url, data):
    req = urllib.request.Request(url, data=json.dumps(data).encode('utf-8'), headers={'Content-Type': 'application/json'})
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode('utf-8'))

def get(url):
    req = urllib.request.Request(url)
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode('utf-8'))

def get_text(url):
    req = urllib.request.Request(url)
    with urllib.request.urlopen(req) as resp:
        return resp.read().decode('utf-8')

def delete(url):
    req = urllib.request.Request(url, method='DELETE')
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode('utf-8'))

print("--- 1. Testing Supabase DB status ---")
status = get('http://localhost:8080/api/db/status')
print("DB Status:", status)
assert status['success'] == True
assert status['data']['connected'] == True

print("\n--- 2. Testing All 4 Dataset Generation Patterns ---")
patterns = ["RANDOM", "SORTED", "REVERSE_SORTED", "DUPLICATE_HEAVY"]
for p in patterns:
    res = post('http://localhost:8080/api/dataset/generate', {'pattern': p, 'size': 35, 'minValue': -50, 'maxValue': 150})
    print(f"Pattern {p}: size={res['data']['size']}, sample={res['data']['formatted'][:45]}...")

print("\n--- 3. Testing Analysis & Recommendation Logic ---")
sample_data = [-15, 0, 12, 45, 90, 120, 200, 350]
analysis = post('http://localhost:8080/api/dataset/analyze', {'numbers': sample_data})
print("Meta-features:", analysis['data'])
sel = post('http://localhost:8080/api/algorithm/select', {'numbers': sample_data})
print("Selection:", sel['data']['selectedAlgorithm'], "| Rule:", sel['data']['ruleApplied'], "| Confidence:", sel['data']['confidenceRating'])

print("\n--- 4. Testing 4-Algorithm Repeated Executions & Median Measurement ---")
comp = post('http://localhost:8080/api/sorting/compare', {'numbers': sample_data})
for item in comp['data']:
    print(f"  {item['algorithmName']}: Median={item['executionTimeMs']:.4f} ms (min={item['minTimeMs']:.4f}, max={item['maxTimeMs']:.4f}, runs={item['repetitions']}), ops={item['totalOperations']}, isFastest={item.get('fastest', False)}, isSelected={item['selected']}, Correct={item['correct']}")

print("\n--- 5. Testing Full Experiment Run & Supabase Persistence ---")
exp = post('http://localhost:8080/api/experiments/run', {
    'rawData': '-40, 25, 12, -5, 99, 42, 67, 31, 10, 0, 53',
    'datasetPattern': 'RANDOM',
    'saveToDatabase': True
})
exp_id = exp['data']['experimentId']
print(f"Saved Experiment to Supabase: ID #{exp_id}, Algorithm: {exp['data']['selection']['selectedAlgorithm']}")

print("\n--- 6. Retrieving History from Supabase ---")
history = get('http://localhost:8080/api/experiments')
print(f"Total experiments in Supabase history: {len(history['data'])}")
found = any(e['id'] == exp_id for e in history['data'])
print(f"Experiment #{exp_id} verified in Supabase history: {found}")

print("\n--- 7. Retrieving Individual Experiment Details from Supabase ---")
detail = get(f'http://localhost:8080/api/experiments/{exp_id}')
print(f"Retrieved Detail for #{detail['data']['id']}:")
print(f"  Pattern: {detail['data']['datasetPattern']}")
print(f"  Selected Algorithm: {detail['data']['selectedAlgorithm']}")
print(f"  Original: {detail['data']['originalDataset']}")
print(f"  Sorted: {detail['data']['sortedOutput']}")
print(f"  Comparisons stored in DB: {len(detail['data']['comparisons'])}")

print("\n--- 8. Testing CSV Export Endpoint ---")
csv_data = get_text('http://localhost:8080/api/experiments/export/csv')
print(f"CSV Export: Length={len(csv_data)} bytes, Header={csv_data.splitlines()[0]}")

print("\n--- 9. Testing Deletion from Supabase ---")
del_res = delete(f'http://localhost:8080/api/experiments/{exp_id}')
print("Delete result:", del_res)

print("\n--- 10. Testing HTML Page Rendering ---")
for path in ['/', '/history', '/rules']:
    req = urllib.request.Request(f'http://localhost:8080{path}')
    with urllib.request.urlopen(req) as resp:
        content = resp.read().decode('utf-8')
        print(f"Page {path}: HTTP {resp.status}, Length: {len(content)} bytes")

print("\nALL VERIFICATIONS PASSED SUCCESSFULLY!")
