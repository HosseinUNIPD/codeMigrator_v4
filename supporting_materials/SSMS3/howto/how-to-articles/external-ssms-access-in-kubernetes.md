# External SSMS access in Kubernetes

External SSMS access in Kubernetes is important for standalone deployments as well as in the context of mPower because access needs to be:

1.  Provided to the outside, at least for AST
2.  Loadbalanced
3.  Sticky-sessioned

## Kubernetes Concepts for External Access

Generally speaking, Kubernetes doesn't expose anything except API endpoints (to use with kubectl or other API clients) to the outside world by default. Whenever a service should be reachable from the outside it needs special configuration. Cloud providers such as AWS, GCP, and Azure often automate this process, but bare-metal deployments do not.

Networking in general and in particular for distributed systems, including Kubernetes, is difficult. As such, this how-to doesn't cover many networking concepts but tries to show different possibilities for exposing services to the outside world.

Exposing services in Kubernetes can be achieved using one or more of these concepts: NodePort, HostNetwork, LoadBalancer or Ingress. There are

### Load Balancer

  

### Ingress

  

[This SO answer](https://stackoverflow.com/questions/45079988/ingress-vs-load-balancer) discusses the differences some more.

## Step-by-step guide

  

## Related articles

*   Page:
    
    [Release Notes SSMS 3.9.250808](/confluence/display/SSMS/Release+Notes+SSMS+3.9.250808)
    
*   Page:
    
    [Release Notes SSMS 3.7.250731](/confluence/display/SSMS/Release+Notes+SSMS+3.7.250731)
    
*   Page:
    
    [Release Notes SSMS 3.7.250708](/confluence/display/SSMS/Release+Notes+SSMS+3.7.250708)
    
*   Page:
    
    [Release Notes SSMS 3.9.250514](/confluence/display/SSMS/Release+Notes+SSMS+3.9.250514)
    
*   Page:
    
    [Release Notes SSMS 3.9.250221](/confluence/display/SSMS/Release+Notes+SSMS+3.9.250221)