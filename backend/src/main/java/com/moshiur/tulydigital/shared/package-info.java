/**
 * Shared kernel: base entity, generic CRUD service and controller, transaction DTOs, storage, web and security helpers.<p>Open module: every module may use any of its types. It must not depend on any business module.
 */
@ApplicationModule(displayName = "Shared kernel", type = ApplicationModule.Type.OPEN)
package com.moshiur.tulydigital.shared;

import org.springframework.modulith.ApplicationModule;
