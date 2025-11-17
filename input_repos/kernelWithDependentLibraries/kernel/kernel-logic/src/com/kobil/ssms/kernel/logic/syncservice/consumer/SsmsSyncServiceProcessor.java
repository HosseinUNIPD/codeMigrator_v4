package com.kobil.ssms.kernel.logic.syncservice.consumer;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.user.UserSessionDto;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * This class is used to process ABS synchronization tasks.
 * 
 * @author Tarana Desai
 *
 */
@ApplicationScoped
public class SsmsSyncServiceProcessor {

	@Inject
	UserSession userSession;

	public <T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> void process(T task) {

		UserSessionDto userSessionDto = task.getUserSession();

		if (userSession.getRole() == null) {
			userSession.setRole((userSessionDto == null) ? null : userSessionDto.getRole());
		}

		if (userSession.getCommonName() == null || userSession.getCommonName().isEmpty()) {
			userSession.setCommonName((userSessionDto == null) ? null : userSessionDto.getCommonName());
		}

		P taskHandler = CDIUtils.getReference(task.getTaskHandlerClass());
		
		taskHandler.executeTask(task);
	}
}
