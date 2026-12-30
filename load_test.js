import http from 'k6/http';
import {check} from 'k6';

export const options = {
    scenarios: {
        ramp_to_break: {
            executor: 'ramping-arrival-rate',
            startRate: 500,
            timeUnit: '1s',
            preAllocatedVUs: 200,
            maxVUs: 3000, // Raise if k6 logs "dropped_iterations" / insufficient VUs
            stages: [
                { target: 500, duration: '30s' },   // Warm-up / baseline
                { target: 1000, duration: '1m' },
                { target: 2000, duration: '1m' },
                { target: 2500, duration: '1m' },
                { target: 3000, duration: '2m' },
                { target: 3500, duration: '2m' },
                { target: 4000, duration: '2m' },
                { target: 5000, duration: '2m' },
                { target: 7000, duration: '3m' },
                { target: 10000, duration: '3m' },   // Peak target
            ],
        },
    },
    thresholds: {
        http_req_failed: [
            { threshold: 'rate<0.05', abortOnFail: true, delayAbortEval: '10s' },
        ],
        http_req_duration: [
            { threshold: 'p(99)<1000', abortOnFail: true, delayAbortEval: '10s' },
        ],
    },
};

export default function () {
    const taken = Math.random() < 0.5;
    const name = taken
        ? `user${1 + Math.floor(Math.random() * 8500000)}`
        : `new_${__VU}_${__ITER}`;
    const res = http.get(`http://localhost:8080/usernames/${name}`,
        {tags: {name: taken ? 'taken' : 'new'}});
    check(res, {'status 200': r => r.status === 200});
}