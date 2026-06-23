const fs = require('fs');
const path = require('path');

function isCorrect(text) {
  if (!text) return false;
  // Clean text to lowercase and remove all characters except letters a-z
  const cleaned = text.toLowerCase().replace(/[^a-z]/g, '');
  return cleaned.includes('stawbey');
}

function main() {
  const resultsPath = path.join(__dirname, 'results-all.json');
  if (!fs.existsSync(resultsPath)) {
    console.error(`Error: results-all.json not found at ${resultsPath}`);
    process.exit(1);
  }

  const results = JSON.parse(fs.readFileSync(resultsPath, 'utf8'));
  const totalRuns = results.metadata.totalRunsPerModel;

  const modelStats = [];

  for (const [modelName, summary] of Object.entries(results.summaries)) {
    const successCount = summary.successCount;
    const failureCount = summary.failureCount;
    const totalRunsForModel = successCount + failureCount;
    const availabilityPercent = totalRunsForModel > 0 ? (successCount / totalRunsForModel) * 100 : 0;
    const avgLatency = summary.averageLatencyMs || 0;

    let correctCount = 0;
    const answersBreakdown = [];

    // Analyze each unique response
    for (const [response, count] of Object.entries(summary.responses)) {
      const correct = isCorrect(response);
      if (correct) {
        correctCount += count;
      }
      answersBreakdown.push({
        response,
        count,
        correct
      });
    }

    // Intelligence score is the correctness rate among successful responses
    const intelligenceScore = successCount > 0 ? (correctCount / successCount) * 100 : 0;
    // Overall score combines availability and correctness
    const overallScore = totalRunsForModel > 0 ? (correctCount / totalRunsForModel) * 100 : 0;

    modelStats.push({
      modelName,
      availabilityPercent,
      successCount,
      totalRuns: totalRunsForModel,
      avgLatency,
      correctCount,
      intelligenceScore,
      overallScore,
      answersBreakdown
    });
  }

  // Generate markdown report
  let md = `# NVIDIA API Multi-Model Availability & Intelligence Report\n\n`;
  md += `This report summarizes the benchmark run executed on **${new Date(results.metadata.startedAt).toLocaleString()}**.\n\n`;
  md += `### Test Parameters:\n`;
  md += `- **Prompt**: "${results.metadata.prompt}"\n`;
  md += `- **Runs per Model**: ${totalRuns}\n`;
  md += `- **Total Attempted Requests**: ${results.metadata.models.length * totalRuns}\n`;
  md += `- **Execution Duration**: ${results.metadata.totalDurationSeconds} seconds\n\n`;

  md += `## 📊 Comparison Matrix\n\n`;
  md += `| Model | Availability | Avg Latency | Intelligence Score (Correct/Success) | Overall Accuracy (Correct/Total) |\n`;
  md += `| :--- | :---: | :---: | :---: | :---: |\n`;

  // Sort by overall correctness + availability for the comparison matrix
  const matrixSorted = [...modelStats].sort((a, b) => b.overallScore - a.overallScore || b.availabilityPercent - a.availabilityPercent);
  
  for (const m of matrixSorted) {
    md += `| **${m.modelName}** | ${m.availabilityPercent.toFixed(0)}% (${m.successCount}/${m.totalRuns}) | ${m.avgLatency}ms | ${m.intelligenceScore.toFixed(0)}% (${m.correctCount}/${m.successCount}) | ${m.overallScore.toFixed(0)}% (${m.correctCount}/${m.totalRuns}) |\n`;
  }
  md += `\n---\n\n`;

  // Section 1: Sorted by Availability
  md += `## 📶 Sorted by Availability (Success Rate)\n\n`;
  md += `Higher availability indicates more reliable API endpoints and fewer connection or gateway timeouts.\n\n`;
  
  const availabilitySorted = [...modelStats].sort((a, b) => b.availabilityPercent - a.availabilityPercent || a.avgLatency - b.avgLatency);
  
  availabilitySorted.forEach((m, idx) => {
    let statusBadge = '🔴 Offline';
    if (m.availabilityPercent === 100) statusBadge = '🟢 Stable (100%)';
    else if (m.availabilityPercent >= 50) statusBadge = '🟡 Degraded';
    
    md += `### ${idx + 1}. ${m.modelName}\n`;
    md += `- **Availability**: \`${m.availabilityPercent.toFixed(0)}%\` (${statusBadge})\n`;
    md += `- **Successful/Failed Requests**: ${m.successCount} Success / ${m.totalRuns - m.successCount} Failures\n`;
    md += `- **Average Latency**: \`${m.avgLatency}ms\`\n\n`;
  });

  md += `---\n\n`;

  // Section 2: Sorted by Intelligence Score
  md += `## 🧠 Sorted by Intelligence Score (Correctness rate on strawberry prompt)\n\n`;
  md += `Intelligence Score represents how accurately the model answered the puzzle when the API successfully returned a response. The correct answer is **stawbey**.\n\n`;

  const intelligenceSorted = [...modelStats].sort((a, b) => b.intelligenceScore - a.intelligenceScore || b.successCount - a.successCount);

  intelligenceSorted.forEach((m, idx) => {
    let rating = '❌ Failed';
    if (m.intelligenceScore === 100) rating = '🥇 Perfect (100%)';
    else if (m.intelligenceScore >= 50) rating = '🥈 Mostly Correct';
    else if (m.successCount > 0) rating = '🥉 Weak reasoning';

    md += `### ${idx + 1}. ${m.modelName}\n`;
    md += `- **Intelligence Score**: \`${m.intelligenceScore.toFixed(0)}%\` (${rating})\n`;
    md += `- **Correct Answers**: ${m.correctCount} / ${m.successCount} successful runs\n`;
    md += `- **Unique Answers Provided**: ${m.answersBreakdown.length}\n\n`;
  });

  md += `---\n\n`;

  // Section 3: Detailed Response Insights
  md += `## 🔍 Detailed Model Responses & Correctness breakdown\n\n`;
  for (const m of modelStats) {
    md += `### 🤖 ${m.modelName}\n`;
    md += `- **Total successful runs**: ${m.successCount}\n`;
    if (m.successCount === 0) {
      md += `*No successful responses were recorded for this model.* (All requests failed or timed out)\n\n`;
      continue;
    }

    md += `- **Responses breakdown**:\n`;
    m.answersBreakdown.forEach((ans, aIdx) => {
      const status = ans.correct ? '✅ **CORRECT**' : '❌ **INCORRECT**';
      md += `  - **Response Option ${aIdx + 1}** (${status}, occurred ${ans.count} times):\n`;
      md += `    \`\`\`\n`;
      md += `    ${ans.response.replace(/\n/g, '\n    ')}\n`;
      md += `    \`\`\`\n`;
    });
    md += `\n`;
  }

  const outputPath = path.join(__dirname, 'summary-report.md');
  fs.writeFileSync(outputPath, md, 'utf8');
  console.log(`Summary report generated successfully at: ${outputPath}`);
}

main();
