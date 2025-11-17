package com.kobil.ssms.kernel.presentation.jsf.info;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.Date;
import java.util.Locale;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.model.BoundedRangeModel;
import org.apache.myfaces.trinidad.model.DefaultBoundedRangeModel;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticUtils;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEvent;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEventListener;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.task.OneShotSsmsTask;
import com.kobil.ssms.kernel.logic.task.SsmsTask;
import com.kobil.ssms.kernel.logic.task.SsmsTaskException;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

@Named("diagnosticProgressBean")
@ConversationScoped
public class DiagnosticProgressBean implements DiagnosticsEventListener, Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(DiagnosticProgressBean.class);

	private static String DIAGNOSTICS_PROGRESS = "dialog.diagnosticProgress.gettingDiagnosticsFromNode";
	private static String ZIPPING_DIAGNOSTICS = "dialog.diagnosticProgress.creatingResultFile";
	private static String DIAGNOSTICS_CREATION_STARTED = "dialog.diagnosticProgress.diagnosticsCreationStarted";
	private static String DIAGNOSTICS_CREATION_FINISHED = "dialog.diagnosticProgress.diagnosticsCreated";
	private static String DIAGNOSTICS_FILE_CREATION_SUCCEEDED = "dialog.diagnosticProgress.diagnosticsFileCreationSucceeded";
	private static String LATEST_CREATED_DIAGNOSTICS = "dialog.diagnosticProgress.latestCreatedDiagnostics";
	private static String DIAGNOSTICS_CREATION_FINISHED_ERROR = "dialog.diagnosticProgress.diagnosticsCreationFinishedError";
	private static String DIAGNOSTICS_FILE_CREATION_FAILED = "dialog.diagnosticProgress.diagnosticsFileCreationFailed";

	private boolean isCreating = false;
	private boolean isCreated = false;
	private boolean runPoller = false;
	private boolean runPollerLastTime = true;
	private File latestGeneratedDiagnosticsFile;
	private String progressText;
	private Locale currentLocale;

	private Date logDate;

	private DiagnosticsEventListener diagnosticsEventListener;

	protected volatile DefaultBoundedRangeModel progressModel;
	
	private transient Severity resultSeverity;

	private String resultMessage;

	@Inject
	transient LocaleBean localeBean;

	@Inject
	private transient JSFKernelBean jsfKernelBean;

	@Inject
	private transient TenantContext tenantContext;
	
	@Inject
	SsmsTasksManager ssmsTasksManager;

	public BoundedRangeModel getProgressModel() {
		return progressModel;
	}

	@PostConstruct
	private void init() {
		currentLocale = localeBean.getLocale();

		// set initial log file dates
		setLogDate(new Date());

		// get the latest generated diagnostics file
		getLatestGeneratedDiagnosticsFile();
	}

	private void start() {
		diagnosticsEventListener = this;
		
		SsmsTask diagnosticsTask = new OneShotSsmsTask(tenantContext.getKsTenantId(), StringUtils.EMPTY, StringUtils.EMPTY) {
			
			@Override
			public void runTask() {
				// start the progress poller
				runPollerLastTime = false;
				
				setRunPoller(true);
				
				try {
					KernelCommunicationInterface kernelCommunication = CDIUtils
							.getReference(KernelCommunicationInterface.class);
					kernelCommunication.getDiagnostics(diagnosticsEventListener, logDate);
				} catch (LogicLayerException e) {
					logger.error("Getting diagnostics failed:", e);
					traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue("Getting diagnostics failed"));
				} catch (IOException e) {
					traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue("Getting diagnostics failed"));
					logger.error("Getting diagnostics failed:", e);
				} finally {
					// now the poller shall run one more time and stop after that
					runPollerLastTime = true;
				}
				traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue("Getting diagnostics was successfully"));
				
			}
		};

		try {
			logger.info("start diagnostics task");
			ssmsTasksManager.execute(diagnosticsTask);
		} catch (SsmsTaskException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * Action called when cancel is pressed.
	 */
	public void action_cancel() {
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
	}

	/**
	 * Action called when create is pressed.
	 */
	public void action_create() {
		start();
	}

	/**
	 * Action called when download is pressed.
	 */
	public void action_download() {
		OutputStream outStream = null;
		FileInputStream fileInputStream = null;

		logger.info("Download of diagnostics started");

		try {
			FacesContext facesContext = FacesContext.getCurrentInstance();
			ExternalContext externalContext = facesContext.getExternalContext();
			externalContext.responseReset();
			externalContext.setResponseContentType("text/plain");
			externalContext.addResponseHeader("Content-Disposition", "attachment;filename=\""
					+ latestGeneratedDiagnosticsFile.getName() + "\"");

			outStream = externalContext.getResponseOutputStream();

			fileInputStream = new FileInputStream(latestGeneratedDiagnosticsFile);
			byte[] buffer = new byte[1024 * 16];

			int len;
			while ((len = fileInputStream.read(buffer)) > 0) {
				outStream.write(buffer, 0, len);
				outStream.flush();
			}

			facesContext.responseComplete();
			logger.info("Downloading diagnostics file " + latestGeneratedDiagnosticsFile.getName() + " done.");
		} catch (IOException e) {
			logger.error("Can't write file " + latestGeneratedDiagnosticsFile.getName(), e);
		} finally {
			StreamUtils.close(fileInputStream);
			StreamUtils.close(outStream);
		}
	}

	public boolean isCreatingDiagnostics() {
		return isCreating;
	}

	public boolean isDiagnosticsCreated() {
		return isCreated;
	}

	public String getProgressText() {
		return progressText;
	}

	public String getLatestCreatedDiagnosticsText() {
		if (latestGeneratedDiagnosticsFile == null) {
			return null;
		}

		return SSMSMessages.getMessage(LATEST_CREATED_DIAGNOSTICS, currentLocale,
				latestGeneratedDiagnosticsFile.getName());
	}

	private void getLatestGeneratedDiagnosticsFile() {
		latestGeneratedDiagnosticsFile = DiagnosticUtils.getLatestCreatedDiagnostics();
	}

	public boolean isDiagnosticsFileCreated() {
		return latestGeneratedDiagnosticsFile == null ? false : true;
	}

	@Override
	public void diagnosticsUpdate(DiagnosticsEvent diagnosticsEvent) {
		switch (diagnosticsEvent.getDiagnosticsEventType()) {
		case UNKNOWN:
			break;
		case PROGRESS_CHANGED:
			progressModel.setValue(diagnosticsEvent.getProgressValue());
			//$FALL-THROUGH$
		case NODE_CHANGED:
			progressText = SSMSMessages.getMessage(DIAGNOSTICS_PROGRESS, currentLocale,
					diagnosticsEvent.getCurrentNode(), progressModel.getValue(), progressModel.getMaximum());
			break;
		case DIAGNOSTICS_CREATION_STARTED:
			progressModel = new DefaultBoundedRangeModel(diagnosticsEvent.getProgressMin(),
					diagnosticsEvent.getProgressMax());
			progressText = SSMSMessages.getMessage(DIAGNOSTICS_CREATION_STARTED, currentLocale);
			isCreating = true;
			isCreated = false;
			break;
		case ZIPPING_RESULT:
			progressText = SSMSMessages.getMessage(ZIPPING_DIAGNOSTICS, currentLocale);
			break;
		case DIAGNOSTICS_CREATION_FINISHED:
			getLatestGeneratedDiagnosticsFile();
			
			if (latestGeneratedDiagnosticsFile != null) {
				progressText = SSMSMessages.getMessage(DIAGNOSTICS_CREATION_FINISHED, currentLocale,
						latestGeneratedDiagnosticsFile.getName());
				
				resultSeverity = FacesMessage.SEVERITY_INFO;
				resultMessage = SSMSMessages.getMessage(DIAGNOSTICS_FILE_CREATION_SUCCEEDED, currentLocale);
			} else {
				progressText = SSMSMessages.getMessage(DIAGNOSTICS_CREATION_FINISHED_ERROR, currentLocale);
				
				resultSeverity = FacesMessage.SEVERITY_ERROR;
				resultMessage = SSMSMessages.getMessage(DIAGNOSTICS_FILE_CREATION_FAILED, currentLocale);;
			}
			
			isCreating = false;
			isCreated = true;
			break;
		}
	}

	/**
	 * @return the logDate
	 */
	public Date getLogDate() {
		return logDate;
	}

	/**
	 * @param logDate the logDate to set
	 */
	public void setLogDate(Date logDate) {
		this.logDate = logDate;
	}

	/**
	 * @return the runPoller
	 */
	public boolean isRunPoller() {
		if (runPoller && runPollerLastTime) {
			if (resultMessage != null && resultSeverity != null) {
				jsfKernelBean.addFacesMessage(resultSeverity, resultMessage);
				resultMessage = null;
				resultSeverity = null;
			}
			
			runPollerLastTime = false;
			setRunPoller(false);
			return true;
		}
		
		return runPoller;
	}

	/**
	 * @param runPoller the runPoller to set
	 */
	public void setRunPoller(boolean runPoller) {
		this.runPoller = runPoller;
	}
}
