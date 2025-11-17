package com.kobil.ssms.kernel.logic.user;

import com.kobil.ssms.kernel.entity.KernelUserBase;

/**
 * This interface enables modules to veto user renaming. It also allows for
 * updating their data after rename was done, e.g. evict 2nd level cache.
 * 
 * @author Marcus Lippert
 *
 */
public interface UserRenameCallback {

	/**
	 * This method is called after renaming was done. It can be used to clean up
	 * local data like evicting 2nd level caches.
	 * 
	 * @param user
	 */
	void afterRenaming(KernelUserBase user);
}
