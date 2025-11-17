# IBB LTT Summary

The following table summarizes the LTT results of the last few weeks. Many tests were not included due to either being complete failures or having the exact same results as other runs.

## Table

|     |     |     |     |
| --- | --- | --- | --- |
| Test | Success | AST (med/max) | Notes |
| 10k 5ms | No\* | 5s/14s | about 700 RESET 300-6s, ABS Stream 503s |
| 10k 5ms | No  | 182ms/19s  | 3k failed devices, 1.5k Streams not finished |
|     |     |     |     |
| 30k 5ms | No  | 2800ms/36s  | 5k failed devices, ConnectExceptions, 503s from Ingress |
|     |     |     |     |
| 50k 50ms | Yes | 38ms/93ms | Handshake timeouts in Idle (TIS) |
| 50k 10ms | Yes | 38ms/93ms | Handshake timeouts in Idle (TIS) (same as slow) |
| 50k 8ms  | Yes | 66ms/4600ms  | Handshake timeouts in Idle (TIS) |
| 50k 5ms | Run failed due to MongoDB |     |     |
|     |     |     |     |
| 70k 50ms | Yes | 39ms/92ms | Handshake timeouts in Idle (TIS) |
| 70k 10ms | Yes | 47ms/1311ms | Handshake timeouts in Idle (TIS), 2 ABS Streams not reached |
| 70k 8ms  | Yes  | 57ms/2600ms  | Handshake timeouts in Idle (TIS) |
| 70k 5ms | Run failed due to MongoDB |     |     |
|     |     |     |     |
| 90k 50ms | Yes | 37ms/1558ms | Handshake timeouts in Idle (TIS), 3 ABS streams not reached target |
| 90k 10ms | Yes | 49ms/1893ms | Handshake timeouts in Idle (TIS), 4 ABS streams not reached target |
| 90k 8ms  | Yes | 64ms/12s  | Handshake timeouts in Idle (TIS) |
|     |     |     |     |
| 100k 50ms | Yes | 589ms/741ms | Handshake timeouts in Idle (TIS), 3 ABS streams not reached target |
| 100k 50ms | Yes | 54ms/877ms | Handshake timeouts in Idle (TIS), 5 ABS streams not reached |
| 100k 8ms  | Yes | 64ms/2991ms | Handshake timeouts in Idle (TIS) |
| 100k 7ms  | Yes\* | 85ms/7700ms  | 494 Alerts in WaitingServerHello due to missing ignoreTimeGapBetweenLoginParts |
|     |     |     |     |
| 150k 50ms | No  | \-  | Stuck during activation of 50k additional devices (from 100k) |
| 150k 50ms | No     | \-  | Keycloak entered a failure state, 99% of devices failed |
| 150k 7ms | Yes\* | 83ms/4689ms  | 590 Alerts in WaitingServerHello due to missing ignoreTimeGapBetweenLoginParts |
|     |     |     |     |
| 200k 10ms  | No  | 183ms/19s  | 50k activations were done concurrently. 10k ABS streams not finished. <2% AST failures.<br><br>AWS machine was blacklisted during this run; 50k ABS failures might be because of that. |

## Summary

It appears that user login rate has a more direct impact on system load than user numbers. 200k sessions and more should be possible, even at login rates as high as 150 logins/second.

It is to be noted, however, that many tests were affected by temporary instability. Repeating tests often lead the vastly different results.