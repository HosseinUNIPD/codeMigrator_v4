package com.kobil.ssms.kernel.presentation.jsf.debug;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import javax.faces.context.FacesContext;
import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.HttpMethod;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.TracingUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.Status;


/**
 * 
 * @author Alexandr Tabakov
 * 
 */
public class ActionRequestPhaseListener implements PhaseListener {

	private static final long serialVersionUID = 5714185354364678583L;
	
	public static final String UI_ACTION_TYPE = "UI Action";
	
	private Scope commit;
	
	private TraceManager traceManager = CDIUtils.getReference(TraceManager.class);
	
    @Override
    public void afterPhase(PhaseEvent event) {
    	
		if (!traceManager.isTracingEnable()) {
			return;
		}
    	
        FacesContext context = event.getFacesContext();
        if (!isTraceRequest(context)) {
            return; // Not an ajax postback.
        }
        
        
    	Object response = context.getExternalContext().getResponse();
    	if(response instanceof HttpServletResponse) {
    		HttpServletResponse httpSrvlResponse = ((HttpServletResponse)response);
    		traceManager.putAttribute(Constants.TRACING_STATUS_CODE, AttributeValue.stringAttributeValue(String.valueOf(httpSrvlResponse.getStatus())));
    	}
        
        commit.close();
    }

	@Override
	public void beforePhase(PhaseEvent event) {
		
		if (!traceManager.isTracingEnable()) {
			return;
		}
		
        FacesContext context = event.getFacesContext();

        if (!isTraceRequest(context)) {
            return; 
        }
        
    	Object request = context.getExternalContext().getRequest();
    	if(request instanceof HttpServletRequest) {
    		HttpServletRequest httpSrvlRequest = ((HttpServletRequest)request);
    		String title = httpSrvlRequest.getMethod() + " : " + httpSrvlRequest.getPathInfo();
            Map<String, String> params = context.getExternalContext().getRequestParameterMap();
    		commit = traceManager.startScopedSpan(title);

    		traceManager.setStatus(Status.INTERNAL);
    		traceManager.putAttribute(Constants.TRACING_URL, AttributeValue.stringAttributeValue(httpSrvlRequest.getPathInfo()));
    		traceManager.putAttribute("Method", AttributeValue.stringAttributeValue(httpSrvlRequest.getMethod()));
    		traceManager.putAttributes(() -> createAttributes(params));
    		traceManager.putAttribute(Constants.TRACING_TYPE_TAG, AttributeValue.stringAttributeValue(UI_ACTION_TYPE));
    	}
	}

	@Override
	public PhaseId getPhaseId() {
		return PhaseId.RESTORE_VIEW;
	}	
	
	private boolean isTraceRequest(FacesContext facesContext) {
        if (!(facesContext.isPostback() && facesContext.getPartialViewContext().isAjaxRequest())) {
        	Object request = facesContext.getExternalContext().getRequest();
        	if(request instanceof HttpServletRequest) { 
        		String method = ((HttpServletRequest)request).getMethod();
		        switch (method) {
		        	case HttpMethod.GET:
		    		case HttpMethod.POST:
		    		case HttpMethod.PUT:
		    			return true;
		    		default:
		    			return false;
		    		}
	        	}
        }
		return false;
	}
	
	private Map<String, AttributeValue> createAttributes(Map<String, String> params) {
		Map<String, AttributeValue> attributes = new HashMap<>();
		Iterator<Entry<String, String>> it = params.entrySet().iterator();
	    while (it.hasNext()) {
	        Map.Entry<String, String> pair = it.next();
	        attributes.put(pair.getKey(), TracingUtils.getStringAttributeValue(pair.getValue()));
	    }
		
		return attributes;
	}		

}
