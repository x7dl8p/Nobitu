# NVIDIA API Multi-Model Availability & Intelligence Report

This report summarizes the benchmark run executed on **3/6/2026, 12:23:10 pm**.

### Test Parameters:
- **Prompt**: "if we remove all r from strawberry what remains ?"
- **Runs per Model**: 100
- **Total Attempted Requests**: 1000
- **Execution Duration**: 1653 seconds

## 📊 Comparison Matrix

| Model | Availability | Avg Latency | Intelligence Score (Correct/Success) | Overall Accuracy (Correct/Total) |
| :--- | :---: | :---: | :---: | :---: |
| **meta/llama-3.1-8b-instruct** | 100% (100/100) | 557ms | 97% (97/100) | 97% (97/100) |
| **qwen/qwen3.5-397b-a17b** | 98% (98/100) | 8951ms | 93% (91/98) | 91% (91/100) |
| **stepfun-ai/step-3.7-flash** | 77% (77/100) | 29681ms | 100% (77/77) | 77% (77/100) |
| **meta/llama-4-maverick-17b-128e-instruct** | 68% (68/100) | 16301ms | 100% (68/68) | 68% (68/100) |
| **nvidia/nemotron-3-nano-omni-30b-a3b-reasoning** | 80% (80/100) | 8982ms | 76% (61/80) | 61% (61/100) |
| **qwen/qwen3-coder-480b-a35b-instruct** | 78% (78/100) | 4970ms | 73% (57/78) | 57% (57/100) |
| **z-ai/glm-5.1** | 33% (33/100) | 20612ms | 100% (33/33) | 33% (33/100) |
| **moonshotai/kimi-k2.6** | 8% (8/100) | 28871ms | 88% (7/8) | 7% (7/100) |
| **mistralai/mistral-large-3-675b-instruct-2512** | 6% (6/100) | 46325ms | 67% (4/6) | 4% (4/100) |
| **minimaxai/minimax-m2.7** | 11% (11/100) | 47524ms | 0% (0/11) | 0% (0/100) |

---

## 📶 Sorted by Availability (Success Rate)

Higher availability indicates more reliable API endpoints and fewer connection or gateway timeouts.

### 1. meta/llama-3.1-8b-instruct
- **Availability**: `100%` (🟢 Stable (100%))
- **Successful/Failed Requests**: 100 Success / 0 Failures
- **Average Latency**: `557ms`

### 2. qwen/qwen3.5-397b-a17b
- **Availability**: `98%` (🟡 Degraded)
- **Successful/Failed Requests**: 98 Success / 2 Failures
- **Average Latency**: `8951ms`

### 3. nvidia/nemotron-3-nano-omni-30b-a3b-reasoning
- **Availability**: `80%` (🟡 Degraded)
- **Successful/Failed Requests**: 80 Success / 20 Failures
- **Average Latency**: `8982ms`

### 4. qwen/qwen3-coder-480b-a35b-instruct
- **Availability**: `78%` (🟡 Degraded)
- **Successful/Failed Requests**: 78 Success / 22 Failures
- **Average Latency**: `4970ms`

### 5. stepfun-ai/step-3.7-flash
- **Availability**: `77%` (🟡 Degraded)
- **Successful/Failed Requests**: 77 Success / 23 Failures
- **Average Latency**: `29681ms`

### 6. meta/llama-4-maverick-17b-128e-instruct
- **Availability**: `68%` (🟡 Degraded)
- **Successful/Failed Requests**: 68 Success / 32 Failures
- **Average Latency**: `16301ms`

### 7. z-ai/glm-5.1
- **Availability**: `33%` (🔴 Offline)
- **Successful/Failed Requests**: 33 Success / 67 Failures
- **Average Latency**: `20612ms`

### 8. minimaxai/minimax-m2.7
- **Availability**: `11%` (🔴 Offline)
- **Successful/Failed Requests**: 11 Success / 89 Failures
- **Average Latency**: `47524ms`

### 9. moonshotai/kimi-k2.6
- **Availability**: `8%` (🔴 Offline)
- **Successful/Failed Requests**: 8 Success / 92 Failures
- **Average Latency**: `28871ms`

### 10. mistralai/mistral-large-3-675b-instruct-2512
- **Availability**: `6%` (🔴 Offline)
- **Successful/Failed Requests**: 6 Success / 94 Failures
- **Average Latency**: `46325ms`

---

## 🧠 Sorted by Intelligence Score (Correctness rate on strawberry prompt)

Intelligence Score represents how accurately the model answered the puzzle when the API successfully returned a response. The correct answer is **stawbey**.

### 1. stepfun-ai/step-3.7-flash
- **Intelligence Score**: `100%` (🥇 Perfect (100%))
- **Correct Answers**: 77 / 77 successful runs
- **Unique Answers Provided**: 76

### 2. meta/llama-4-maverick-17b-128e-instruct
- **Intelligence Score**: `100%` (🥇 Perfect (100%))
- **Correct Answers**: 68 / 68 successful runs
- **Unique Answers Provided**: 63

### 3. z-ai/glm-5.1
- **Intelligence Score**: `100%` (🥇 Perfect (100%))
- **Correct Answers**: 33 / 33 successful runs
- **Unique Answers Provided**: 31

### 4. meta/llama-3.1-8b-instruct
- **Intelligence Score**: `97%` (🥈 Mostly Correct)
- **Correct Answers**: 97 / 100 successful runs
- **Unique Answers Provided**: 2

### 5. qwen/qwen3.5-397b-a17b
- **Intelligence Score**: `93%` (🥈 Mostly Correct)
- **Correct Answers**: 91 / 98 successful runs
- **Unique Answers Provided**: 58

### 6. moonshotai/kimi-k2.6
- **Intelligence Score**: `88%` (🥈 Mostly Correct)
- **Correct Answers**: 7 / 8 successful runs
- **Unique Answers Provided**: 8

### 7. nvidia/nemotron-3-nano-omni-30b-a3b-reasoning
- **Intelligence Score**: `76%` (🥈 Mostly Correct)
- **Correct Answers**: 61 / 80 successful runs
- **Unique Answers Provided**: 51

### 8. qwen/qwen3-coder-480b-a35b-instruct
- **Intelligence Score**: `73%` (🥈 Mostly Correct)
- **Correct Answers**: 57 / 78 successful runs
- **Unique Answers Provided**: 73

### 9. mistralai/mistral-large-3-675b-instruct-2512
- **Intelligence Score**: `67%` (🥈 Mostly Correct)
- **Correct Answers**: 4 / 6 successful runs
- **Unique Answers Provided**: 6

### 10. minimaxai/minimax-m2.7
- **Intelligence Score**: `0%` (🥉 Weak reasoning)
- **Correct Answers**: 0 / 11 successful runs
- **Unique Answers Provided**: 1
