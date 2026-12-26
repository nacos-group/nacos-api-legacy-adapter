/*
 * Copyright 1999-2023 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.alibaba.nacos.legacy.adapter.autoconfigure;

import com.alibaba.nacos.legacy.adapter.console.NamespaceController;
import com.alibaba.nacos.legacy.adapter.console.ServerStateController;
import com.alibaba.nacos.legacy.adapter.console.v2.NamespaceControllerV2;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Explicit registration of the legacy console controllers.
 *
 * <p>The adapter is deployed as a Nacos plugin jar. Spring's component scan enumerates class resources through the
 * classpath, which does not see plugin jars on Nacos 3.3.1 (Spring Framework 7), although the classes themselves
 * are loadable. Registering by class name via {@link Import} avoids that resource scan. Kept as a separate list so
 * the server web context can reuse it.
 *
 * @author xiweng.yy
 */
@Configuration(proxyBeanMethods = false)
@Import({com.alibaba.nacos.legacy.adapter.console.HealthController.class, NamespaceController.class,
        ServerStateController.class, com.alibaba.nacos.legacy.adapter.console.v2.HealthControllerV2.class,
        NamespaceControllerV2.class})
public class LegacyAdapterConsoleControllers {
}
