package com.kobil.ssms.kernel.logic.user;

import java.io.Serializable;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.user.KernelUserException.ErrorCode;

/**
 * Handles the renaming of users and the eviction of the related query cache regions
 *
 * @author Simon Kulessa
 * @since 1.14.12 (Kernel)
 */
@ApplicationScoped
public class RenameUserLogic implements Serializable {

	private static final long serialVersionUID = 6761737642119967581L;
	
	// TODO: FIXME
//	private static final String REGIONS_NAMES_USER_BY_LOGIN_ID = KernelUser.QUERY_REGION_GET_KERNEL_USER_BY_LOGINID + "#" + KernelUser.QUERY_REGION_GET_SVM_KERNEL_USER_BY_LOGINID;

	@Inject
	UserManager userManager;

	@Inject
	TransactionLogic transactionLogic;
	
	@Inject
	KernelCommunicationInterface kernelCommunicationLogic;

	public void renameUser(String userLoginId, String newUserLoginId) throws KernelUserException {

		try {
			// verify that no transaction is active
			// if a transaction is active the operation can not be completed
			transactionLogic.enforceTransactionNotActive();

			// trigger the renaming of the user
			userManager.renameUser(userLoginId, newUserLoginId);

			// if the user was succesfully renamed, trigger the eviction of the region names which are linked to the userLoginId
			//kernelCommunicationLogic.triggerEvict2ndCache(null, null, REGIONS_NAMES_USER_BY_LOGIN_ID);

		} catch (LogicLayerException e) {
			throw new KernelUserException(ErrorCode.GENERAL_ERROR, e.getMessage());
		}
	}
}
