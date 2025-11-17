package com.kobil.ssms.kernel.logic.logic.tenant;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantRuntimeException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.logic.util.LoggerUtils;

/**
 * This class represents the current tenant in current request context.
 *
 * @author Tarana Desai
 *
 */
@RequestScoped
public class TenantContext implements Serializable {
	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(TenantContext.class);

	public static final String MSG_TENANT_NOT_INITIALIZED = "Tenant has not been initialized in current context.";

	protected UUID ksTenantId;
	protected String tenantId;

	@Inject
	protected KernelTenantLogic kernelTenantLogic;

	@Inject
	protected MasterTenant masterTenant;

	private transient Deque<CurrentTenantBackup> currentTenantsBackup;

	/**
	 * This marks the case, where we force MASTER tenant, because we couldn't determine
	 * the tenant during AppBinding. 
	 * TODO: Maybe, we can find a more ASM-local construct to provide the information from detecting it 
	 * in ASMServlet to using it in ASMMessageHandler or AppBindingV2. 
	 */
	private String unresolvableTenant;
	private KernelTenantException.ErrorCode kernelTenantErrorCode;

	private class CurrentTenantBackup {
		private UUID ksTenantId;
		private String tenantId;

		public CurrentTenantBackup(UUID ksTenantId, String tenantId) {
			this.ksTenantId = ksTenantId;
			this.tenantId = tenantId;
		}

		public UUID getKsTenantId() {
			return ksTenantId;
		}

		public String getTenantId() {
			return tenantId;
		}

	}

	/**
	 * Returns current Tenant internal ID, if it is set, otherwise throws
	 * {@link KernelTenantRuntimeException}.
	 *
	 * @return Tenant internal ID.
	 *
	 * @throws KernelTenantRuntimeException if current tenant has not been
	 *                                      initialized in tenant context.
	 */
	public UUID getKsTenantId() {
		if (ksTenantId == null) {
			KernelTenant tenantFromContext = getTenantFromSessionContext();

			fillTenantContext(tenantFromContext);

			logger.trace(() -> String.format("Retrieve current tenant[%s, %s] from session context",
					tenantFromContext.getTenantId(), tenantFromContext.getId()));
		}

		return ksTenantId;
	}

	/**
	 * Returns current Tenant-ID, if it is set, otherwise throws
	 * {@link KernelTenantRuntimeException}.
	 *
	 * @return Tenant-ID.
	 *
	 * @throws KernelTenantRuntimeException if current tenant has not been
	 *                                      initialized in tenant context.
	 */
	public String getTenantId() {
		if (tenantId == null) {
			KernelTenant tenantFromContext = getTenantFromSessionContext();

			fillTenantContext(tenantFromContext);

			logger.trace(() -> String.format("Retrieve current tenant[%s, %s] from session context",
					tenantFromContext.getTenantId(), tenantFromContext.getId()));
		}

		return tenantId;
	}

	/**
	 * Returns suspension state, if it is set, otherwise throws
	 * {@link KernelTenantException}.
	 *
	 * @throws KernelTenantException
	 *
	 */
	public boolean isSuspended() throws KernelTenantException {
		return kernelTenantLogic.getKernelTenantByTenantId(tenantId).isSuspended();
	}

	/**
	 * Initializes given tenant with Tenant-ID({@code ksTenantId}) to current tenant
	 * context, if it is valid. If given Tenant-ID({@code ksTenantId}) is null then
	 * default tenant will be set to the context.
	 *
	 * @param ksTenantId Tenant internal ID ({@code UUID})
	 *
	 * @throws KernelTenantException if tenant not found with given
	 *                               {@code ksTenantId} or tenant is not in valid
	 *                               state such as deactivated or suspended.
	 */
	public void initTenantByKsTenantId(@Nullable UUID ksTenantId) throws KernelTenantException {
		try {
			KernelTenant tenant = kernelTenantLogic.validateAndGetTenant(ksTenantId);

			LoggerUtils.setMdcTenantInfo(tenant.getMDCLogInfo());

			fillTenantContext(tenant);

			logger.trace(() -> String.format("Initialized Tenant[%s, %s]", this.ksTenantId, this.tenantId));

			kernelTenantLogic.enableFilter(this.ksTenantId);
		} catch (KernelTenantException e) {
			resetTenantContext();
			throw e;
		}
	}

	/**
	 * Initializes given tenant with Tenant Login ID({@code tenantId}) to current
	 * tenant context, if it is valid. If given Tenant Login ID({@code tenantId}) is
	 * null or empty then default tenant will be set to the context.
	 *
	 * @param tenantId - Tenant login ID
	 *
	 * @throws KernelTenantException if tenant not found with given {@code tenantId}
	 *                               or tenant is not in valid state such as
	 *                               deactivated or suspended.
	 *                               ErrorCode.TENANT_NOT_FOUND,
	 *                               ErrorCode.TENANT_PASSIVE,
	 *                               ErrorCode.TENANT_SUSPENDED
	 */
	public void initTenantByTenantLoginId(@Nullable String tenantId) throws KernelTenantException {
		try {
			KernelTenant tenant = kernelTenantLogic.validateAndGetTenant(tenantId);

			LoggerUtils.setMdcTenantInfo(tenant.getMDCLogInfo());

			fillTenantContext(tenant);

			logger.trace(() -> String.format("Initialized Tenant[%s, %s]", this.ksTenantId, this.tenantId));

			kernelTenantLogic.enableFilter(this.ksTenantId);
		} catch (KernelTenantException e) {
			resetTenantContext();
			throw e;
		}
	}

	/**
	 * Initializes given tenant with Tenant Login ID({@code tenantId}) to current
	 * tenant context and <b>session context</b>, if it is valid. Here, Tenant
	 * validation has <b>less restrictions</b>, for example suspended Tenants are
	 * allowed. If given Tenant Login ID({@code tenantId}) is null or empty then
	 * default tenant will be set to the context.
	 *
	 * </br>
	 * </br>
	 * <b>Note:</b> This methods are used by the application, where there is a
	 * {@link HttpSession} created like Management-GUI.
	 *
	 * @param tenantId - Tenant login ID
	 *
	 * @throws KernelTenantException if tenant not found with given {@code tenantId}
	 *                               or tenant is not in valid state.
	 */
	public void initTenantInSessionContext(@Nullable String tenantId) throws KernelTenantException {
		initTenantLight(tenantId);
		setCurrentTenantToSessionContext();
	}

	/**
	 * Initializes given tenant with Tenant-ID({@code ksTenantId}) to current tenant
	 * context and <b>session context</b>, if it is valid. Here, Tenant validation has
	 * <b>less restrictions</b>, for example suspended Tenants are allowed. If given
	 * Tenant-ID({@code ksTenantId}) is null then default tenant will be set to the
	 * context.
	 *
	 * </br>
	 * </br>
	 * <b>Note:</b> This is used by the application, where there is a
	 * {@link HttpSession} created like Management-GUI.
	 *
	 * @param ksTenantId Tenant internal ID ({@code UUID})
	 *
	 * @throws KernelTenantException if tenant not found with given
	 *                               {@code ksTenantId} or tenant is not in valid
	 *                               state.
	 */
	public void initTenantInSessionContext(@Nullable UUID ksTenantId) throws KernelTenantException {
		initTenantLight(ksTenantId);
		setCurrentTenantToSessionContext();
	}

	/**
	 * Initializes given tenant with Tenant-ID({@code ksTenantId}) to current tenant
	 * context, if it is valid. Here, Tenant validation has <b>less
	 * restrictions</b>, for example suspended Tenants are allowed. If given
	 * Tenant-ID({@code ksTenantId}) is null or tenant is in inactive status- exception will be thrown
	 *
	 * </br>
	 * </br>
	 * <b>Note:</b> This is used by the application, where one need to allow
	 * suspended Tenant to get initialized in current context. For example, it is
	 * allowed to login into Management-GUI/SOAP and run background tasks with suspended Tenant. Also it is used 
	 * not to allow to switch to default mistakenly if ksTenantId is null.
	 *
	 * @param ksTenantId Tenant internal ID ({@code UUID})
	 *
	 * @throws KernelTenantException if tenant not found with given
	 *                               {@code ksTenantId} or tenant is not in valid
	 *                               state.
	 */
	public void initTenantLightNotNull(@Nonnull UUID ksTenantId) throws KernelTenantException {
		try {
			KernelTenant tenant = kernelTenantLogic.getTenantByIdAndValidateLight(ksTenantId);

			LoggerUtils.setMdcTenantInfo(tenant.getMDCLogInfo());

			fillTenantContext(tenant);

			logger.trace(() -> String.format("Initialized Tenant[%s, %s]", this.ksTenantId, this.tenantId));

			kernelTenantLogic.enableFilter(this.ksTenantId);
		} catch (KernelTenantException e) {
			resetTenantContext();
			throw e;
		}
	}

	/**
	 * Initializes given tenant with Tenant-ID({@code ksTenantId}) to current tenant
	 * context, if it is valid. Here, Tenant validation has <b>less
	 * restrictions</b>, for example suspended Tenants are allowed. If given
	 * Tenant-ID({@code ksTenantId}) is null then default tenant will be set to the
	 * context.
	 *
	 * </br>
	 * </br>
	 * <b>Note:</b> This is used by the application, where one need to allow
	 * suspended Tenant to get initialized in current context. For example, it is
	 * allowed to login into Management-GUI/SOAP with suspended Tenant.
	 *
	 * @param ksTenantId Tenant internal ID ({@code UUID})
	 *
	 * @throws KernelTenantException if tenant not found with given
	 *                               {@code ksTenantId} or tenant is not in valid
	 *                               state.
	 */
	public void initTenantLight(@Nullable UUID ksTenantId) throws KernelTenantException {
		try {
			KernelTenant tenant = kernelTenantLogic.validateAndGetTenantLight(ksTenantId);

			LoggerUtils.setMdcTenantInfo(tenant.getMDCLogInfo());

			fillTenantContext(tenant);

			logger.trace(() -> String.format("Initialized Tenant[%s, %s]", this.ksTenantId, this.tenantId));

			kernelTenantLogic.enableFilter(this.ksTenantId);
		} catch (KernelTenantException e) {
			resetTenantContext();
			throw e;
		}
	}

	/**
	 * Initializes given tenant with Tenant-ID({@code tenantId}) to current tenant
	 * context, if it is valid. Here, Tenant validation has <b>less
	 * restrictions</b>, for example suspended Tenants are allowed. If given
	 * Tenant-ID({@code tenantId}) is null then default tenant will be set to the
	 * context.
	 *
	 * </br>
	 * </br>
	 * <b>Note:</b> This is used by the application, where one need to allow
	 * suspended Tenant to get initialized in current context. For example, it is
	 * allowed to login into Management-GUI/SOAP with suspended Tenant.
	 *
	 * @param tenantId Tenant Login ID
	 *
	 * @throws KernelTenantException if tenant not found with given {@code tenantId}
	 *                               or tenant is not in valid state.
	 */
	public void initTenantLight(@Nullable String tenantId) throws KernelTenantException {
		try {
			KernelTenant tenant = kernelTenantLogic.validateAndGetTenantLight(tenantId);

			LoggerUtils.setMdcTenantInfo(tenant.getMDCLogInfo());

			fillTenantContext(tenant);

			logger.trace(() -> String.format("Initialized Tenant[%s, %s]", this.ksTenantId, this.tenantId));

			kernelTenantLogic.enableFilter(this.ksTenantId);
		} catch (KernelTenantException e) {
			resetTenantContext();
			throw e;
		}
	}

	/**
	 * Initializes given tenant with Tenant-ID({@code ksTenantId}) to current tenant
	 * context without any restrictions. Here, This allows to initialize Tenant with
	 * any state, means suspended & passive Tenants are allowed. If given
	 * Tenant-ID({@code ksTenantId}) is null then default tenant will be set to the
	 * context.
	 *
	 * </br>
	 * </br>
	 * <b>Note:</b> This is used by the application, where one need to allow
	 * suspended or passive Tenant to get initialized in current context. For
	 * example, it is allowed to perform JGroup calls with suspended or passive
	 * Tenant.
	 *
	 * @param ksTenantId Tenant internal ID ({@code UUID})
	 *
	 * @throws KernelTenantException if tenant not found with given
	 *                               {@code ksTenantId}.
	 */
	public void initTenantWithoutRestriction(@Nullable UUID ksTenantId) throws KernelTenantException {
		try {
			KernelTenant tenant = kernelTenantLogic.getTenantOrDefault(ksTenantId);

			LoggerUtils.setMdcTenantInfo(tenant.getMDCLogInfo());

			fillTenantContext(tenant);

			logger.trace(() -> String.format("Initialized Tenant[%s, %s]", this.ksTenantId, this.tenantId));

			kernelTenantLogic.enableFilter(this.ksTenantId);
		} catch (KernelTenantException e) {
			resetTenantContext();
			throw e;
		}
	}

	private CurrentTenantBackup switchTenant(KernelTenant tenant) {
		CurrentTenantBackup curTenantBackup = new CurrentTenantBackup(getKsTenantId(), getTenantId());
		if (this.currentTenantsBackup == null) {
			this.currentTenantsBackup = new ArrayDeque<>();
		}
		this.currentTenantsBackup.push(curTenantBackup);

		fillTenantContext(tenant);

		kernelTenantLogic.enableFilter(this.ksTenantId);
		return curTenantBackup;
	}

	/**
	 * 	This method switched tenant context to master tenant
	 * 	After this method always use the switchBackToCurrentTenant() method.
	 *
	 * @throws {@link KernelTenantRuntimeException} - if the master tenant has been suspended or deactivated.
	 */
	public void switchToMasterTenant() {
		try {
			CurrentTenantBackup curTenantBackup = switchTenant(
					kernelTenantLogic.validateAndGetTenant(masterTenant.getKsTenantId()));
			logger.debug(() -> String.format("Switch to Master Tenant[%s] from Current Tenant[%s]", this.ksTenantId,
					curTenantBackup.getKsTenantId()));
		} catch (KernelTenantException e) {
			throw new KernelTenantRuntimeException(ErrorCode.GENERAL_ERROR,
					String.format("could not switch to Master-Tenant[%s]", masterTenant.getKsTenantId()) + e
							.getMessage());
		}
	}

	/**
	 * 	This method switched tenant context to other tenant.
	 * 	This method can be used for suspended or deactivated tenants. If you do not need it, then use the switchTenant(UUID ksTenantId) method.
	 * 	After this method always use the switchBackToCurrentTenant() method.
	 *
	 * @param ksTenantId - Tenant UUID to which context will be switched
	 *
	 * @throws {@link KernelTenantRuntimeException} - if the tenant is not found.
	 */
	public void switchTenantWithoutRestriction(UUID ksTenantId) {
		try {
			CurrentTenantBackup curTenantBackup = switchTenant(kernelTenantLogic.getTenantOrDefault(ksTenantId));
			logger.debug(() -> String.format("Switch to Tenant[%s] from Current Tenant[%s]", this.ksTenantId,
					curTenantBackup.getKsTenantId()));
		} catch (KernelTenantException e) {
			throw new KernelTenantRuntimeException(e.getErrorCode(),
					String.format("could not switch to Tenant[%s]", ksTenantId) + e.getMessage());
		}
	}

	/**
	 * 	This method switched tenant context to other tenant.
	 * 	After this method always use the switchBackToCurrentTenant() method.
	 *
	 * @param ksTenantId - Tenant UUID to which context will be switched
	 *
	 * @throws {@link KernelTenantRuntimeException} - if the tenant is not found or it has been suspended or deactivated.
	 */
	public void switchTenant(UUID ksTenantId) {
		try {
			CurrentTenantBackup curTenantBackup = switchTenant(kernelTenantLogic.validateAndGetTenant(ksTenantId));
			logger.debug(() -> String.format("Switch to Tenant[%s] from Current Tenant[%s]", this.ksTenantId,
					curTenantBackup.getKsTenantId()));
		} catch (KernelTenantException e) {
			throw new KernelTenantRuntimeException(e.getErrorCode(),
					String.format("could not switch to Tenant[%s]", ksTenantId) + e.getMessage());
		}
	}

	public void switchBackToCurrentTenant() {
		if (this.currentTenantsBackup == null || this.currentTenantsBackup.isEmpty()) {
			throw new KernelTenantRuntimeException(ErrorCode.GENERAL_ERROR, "could not switch back.");
		}

		CurrentTenantBackup curTenantBackup = this.currentTenantsBackup.pop();
		restoreTenantContext(curTenantBackup);

		kernelTenantLogic.enableFilter(this.ksTenantId);

		logger.debug(() -> String.format("Switch back to Current Tenant[%s]", this.ksTenantId));
	}

	private void setCurrentTenantToSessionContext() throws KernelTenantException {
		TenantSessionContext tenantSessionCtx = CDIUtils.getReference(TenantSessionContext.class);
		UserSession userSession = CDIUtils.getReference(UserSession.class);
		if (tenantSessionCtx != null && userSession != null) {
			tenantSessionCtx.setCurrentTenant(this.ksTenantId);
			userSession.setTenantId(this.ksTenantId);
		} else {
			throw new KernelTenantException(KernelTenantException.ErrorCode.GENERAL_ERROR,
					"could not get session context bean");
		}
	}

	/**
	 * Returns current Tenant from session context.
	 *
	 * @return {@link KernelTenant} object
	 *
	 * @throws {@link KernelTenantRuntimeException} - if tenant has not been
	 *                initialized in tenant session context.
	 */
	private KernelTenant getTenantFromSessionContext() {
		TenantSessionContext tenantSessionCtx = CDIUtils.getReference(TenantSessionContext.class);

		if (tenantSessionCtx != null) {
			return tenantSessionCtx.getCurrentTenant();
		}

		throw new KernelTenantRuntimeException(ErrorCode.TENANT_NOT_INITIALIZED, MSG_TENANT_NOT_INITIALIZED);
	}

	public boolean isCurrentTenantMaster() {
		return masterTenant.getKsTenantId().equals(getKsTenantId());
	}

	/**
	 * Checks current-tenant is sub-tenant or not
	 */
	public boolean isSubTenant() {
		return ! isCurrentTenantMaster();
	}

	private void fillTenantContext(KernelTenant tenant) {
		this.tenantId = tenant.getTenantId();
		this.ksTenantId = tenant.getId();
	}

	private void restoreTenantContext(CurrentTenantBackup curTenantBackup) {
		this.ksTenantId = curTenantBackup.getKsTenantId();
		this.tenantId = curTenantBackup.getTenantId();
	}

	private void resetTenantContext() {
		this.tenantId = null;
		this.ksTenantId = null;
	}

	public <T> T execute(UUID tenantId, TenantExecutor.ExecFunc func) throws Exception {
		try {
			switchTenant(tenantId);
			Object apply = func.execute();
			return (T) apply;
		} catch (Exception e) {
			logger.warn(e.getMessage());
			throw e;
		} finally {
			switchBackToCurrentTenant();
		}
	}

	public void execute(UUID tenantId, TenantExecutor.ExecVoid func) throws Exception {
		boolean switchSucceed = true;
		int currentTenantSwitchCount = -1;
		if (this.currentTenantsBackup != null) {
			currentTenantSwitchCount = this.currentTenantsBackup.size();
		}
		try {
			switchTenant(tenantId);
			func.execute();
		} catch (Exception e) {
			logger.warn(e.getMessage());
			if (this.currentTenantsBackup == null || this.currentTenantsBackup.size() == 0 || currentTenantSwitchCount == currentTenantsBackup.size()) {
				switchSucceed = false;
			}
			throw e;
		} finally {
			if (switchSucceed) {
				switchBackToCurrentTenant();
			}
		}
	}

	// ---------------------------------------------------------------------------------------------
	// MUL-656 --> #1 Switch tenant via single method
	//---------------------------------------------------------------------------------------------
	public <T extends Throwable, R > Optional<R> execOrThrow(UUID targetTenantId,
															 Function<UUID, R> actionHandler,
															 Supplier<R> defaultValueHandler,
															 Class<T> exceptionType ) throws T {
		return execOrThrow( targetTenantId, actionHandler, defaultValueHandler, exceptionType, false);
	}

	public <T extends Throwable, R > Optional<R> execOrThrow(UUID targetTenantId,
														Function<UUID, R> actionHandler,
														Supplier<R> defaultValueHandler,
														Class<T> exceptionType,
														boolean suppressException ) throws T {
		Optional<R> result = Optional.empty();

		try {
			// TODO: NOT IMPLEMENTED YED
			// #1 get current tenantId => sourceTenantId
			// #2 switchTenant(targetTenantId);

			/*
			 * Function<UUID, R> actionHandler --> Takes one argument as an example.
			 * In case if we don't need any input argument, we should use Supplier<R>
			 */
			result = Optional.ofNullable(actionHandler.apply(targetTenantId));

			// TODO: NOT IMPLEMENTED YED
			// #3 switchTenant(sourceTenantId);
		} catch (Exception ex) {
			// TODO: NEED TO SAVE GIVEN EXCEPTION INTO THE LOG FILE

			if (!suppressException) {
				try {
					throw exceptionType.getConstructor(String.class).newInstance(ex.getMessage());
				} catch (InstantiationException e) {
				} catch (IllegalAccessException e) {
				} catch (IllegalArgumentException e) {
				} catch (InvocationTargetException e) {
				} catch (NoSuchMethodException e) {
				} catch (SecurityException e) {
				}
			} else {
				R defaultValue = defaultValueHandler.get();

				result = Optional.of(defaultValue);
			}
		}

		return result;
	}

	/**
	 * calls a method that returns a generic value in the context of the given
	 * tenant. No checked exceptions are involved.
	 *
	 * @param <T>        Result type
	 * @param ksTenantId of tenant to switch to
	 * @param call       function to be called
	 * @return result of type {@code T}
	 */
	public <T> T executeWithResultAs(@NotNull UUID ksTenantId, Supplier<T> call) {
		try {
			this.switchTenant(ksTenantId);
			return call.get();
		} finally {
			this.switchBackToCurrentTenant();
		}
	}

	/**
	 * executed void-function, optionally switching the current tenant, if
	 * ksTenantId is present
	 *
	 * @param ksTenantId
	 * @param call
	 */
	public void executeAs(@NotNull Optional<UUID> ksTenantId, Runnable call) {
		try {
			ksTenantId.ifPresent(this::switchTenant);
			call.run();
		} finally {
			ksTenantId.ifPresent(kTid -> this.switchBackToCurrentTenant());
		}
	}

	public void setUnresolvableTenant(String tenantLoginId) {
		this.unresolvableTenant = tenantLoginId;
	}

	public String getUnresolvableTenant() {
		return this.unresolvableTenant;
	}

	public boolean isChoseMasterToHandleError() {
		return unresolvableTenant != null;
	}

	public KernelTenantException.ErrorCode getKernelTenantErrorCode() {
		return kernelTenantErrorCode;
	}

	public void setKernelTenantErrorCode(KernelTenantException.ErrorCode kernelTenantErrorCode) {
		this.kernelTenantErrorCode = kernelTenantErrorCode;
	}
}
