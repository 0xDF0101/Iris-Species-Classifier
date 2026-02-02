let chart = null;

function fillAndPredict(sl, sw, pl, pw) {
    document.getElementById('sepalLength').value = sl;
    document.getElementById('sepalWidth').value = sw;
    document.getElementById('petalLength').value = pl;
    document.getElementById('petalWidth').value = pw;
    predict();
}

async function predict() {
    const data = {
        sepalLength: document.getElementById('sepalLength').value,
        sepalWidth: document.getElementById('sepalWidth').value,
        petalLength: document.getElementById('petalLength').value,
        petalWidth: document.getElementById('petalWidth').value
    };

    try {
        const response = await fetch('/api/iris/predict', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });

        const result = await response.json();

        // 결과 텍스트 업데이트
        document.getElementById('result-area').style.display = 'block';
        document.getElementById('predictedSpecies').innerText = result.predictedSpecies;

        // 차트 그리기
        renderChart(result.probabilities);

    } catch (error) {
        console.error('Error:', error);
        alert('예측 중 오류가 발생했습니다.');
    }
}

function renderChart(probabilities) {
    const ctx = document.getElementById('probabilityChart').getContext('2d');
    const labels = Object.keys(probabilities);
    const values = Object.values(probabilities);

    if (chart) {
        chart.destroy(); // 기존 차트 객체 파괴
    }

    chart = new Chart(ctx, {
        type: 'doughnut', // 'pie'로 바꾸면 꽉 찬 원형이 돼!
        data: {
            labels: labels,
            datasets: [{
                data: values,
                backgroundColor: [
                    'rgba(255, 99, 132, 0.7)', // Setosa (빨강 계열)
                    'rgba(54, 162, 235, 0.7)', // Versicolor (파랑 계열)
                    'rgba(255, 206, 86, 0.7)'  // Virginica (노랑 계열)
                ],
                hoverOffset: 15 // 마우스 올렸을 때 튀어나오는 효과
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom' // 범례 위치
                },
                tooltip: {
                    callbacks: {
                        // 툴팁에 퍼센트 단위 추가
                        label: function(context) {
                            let label = context.label || '';
                            let value = (context.raw * 100).toFixed(2);
                            return `${label}: ${value}%`;
                        }
                    }
                }
            }
        }
    });
}
// function renderChart(probabilities) {
//     const ctx = document.getElementById('probabilityChart').getContext('2d');
//     const labels = Object.keys(probabilities);
//     const values = Object.values(probabilities);
//
//     if (chart) {
//         chart.destroy(); // 기존 차트가 있으면 삭제 후 새로 생성
//     }
//
//     chart = new Chart(ctx, {
//         type: 'bar',
//         data: {
//             labels: labels,
//             datasets: [{
//                 label: '품종별 확률',
//                 data: values,
//                 backgroundColor: [
//                     'rgba(255, 99, 132, 0.5)',
//                     'rgba(54, 162, 235, 0.5)',
//                     'rgba(75, 192, 192, 0.5)'
//                 ],
//                 borderColor: [
//                     'rgba(255, 99, 132, 1)',
//                     'rgba(54, 162, 235, 1)',
//                     'rgba(75, 192, 192, 1)'
//                 ],
//                 borderWidth: 1
//             }]
//         },
//         options: {
//             scales: {
//                 y: { beginAtZero: true, max: 1 }
//             }
//         }
//     });
// }