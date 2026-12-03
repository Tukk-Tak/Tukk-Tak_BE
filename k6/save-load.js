import http from 'k6/http';
import { Counter } from 'k6/metrics';

const success = new Counter('save_success');
const limitExceeded = new Counter('save_limit_exceeded');
const etc = new Counter('save_etc');

const body = open('./body.json');

export const options = {
    scenarios: {
        concurrentSave: {
            executor: 'per-vu-iterations',
            vus: 50,          // 동시에 보내는 수
            iterations: 1,    // 한 명당 1번
        },
    },
};

export default function () {
    const res = http.put('http://localhost:8080/site/save', body, {
        headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${__ENV.TOKEN}`,
        },
    });

    if (res.status >= 200 && res.status < 300) {
        success.add(1);
    } else if (res.status === 403) {
        limitExceeded.add(1);
    } else {
        etc.add(1);
        console.log(`${res.status} ${res.body}`);
    }
}