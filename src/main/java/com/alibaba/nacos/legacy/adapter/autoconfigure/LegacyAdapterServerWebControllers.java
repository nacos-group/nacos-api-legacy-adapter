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

import com.alibaba.nacos.legacy.adapter.config.CapacityController;
import com.alibaba.nacos.legacy.adapter.config.ClientMetricsController;
import com.alibaba.nacos.legacy.adapter.config.CommunicationController;
import com.alibaba.nacos.legacy.adapter.config.ConfigController;
import com.alibaba.nacos.legacy.adapter.config.ConfigOpsController;
import com.alibaba.nacos.legacy.adapter.config.HistoryController;
import com.alibaba.nacos.legacy.adapter.config.ListenerController;
import com.alibaba.nacos.legacy.adapter.config.v2.ConfigControllerV2;
import com.alibaba.nacos.legacy.adapter.config.v2.HistoryControllerV2;
import com.alibaba.nacos.legacy.adapter.core.CoreOpsController;
import com.alibaba.nacos.legacy.adapter.core.NacosClusterController;
import com.alibaba.nacos.legacy.adapter.core.ServerLoaderController;
import com.alibaba.nacos.legacy.adapter.core.v2.CoreOpsV2Controller;
import com.alibaba.nacos.legacy.adapter.core.v2.NacosClusterControllerV2;
import com.alibaba.nacos.legacy.adapter.naming.CatalogController;
import com.alibaba.nacos.legacy.adapter.naming.ClusterController;
import com.alibaba.nacos.legacy.adapter.naming.InstanceController;
import com.alibaba.nacos.legacy.adapter.naming.OperatorController;
import com.alibaba.nacos.legacy.adapter.naming.ServiceController;
import com.alibaba.nacos.legacy.adapter.naming.v2.CatalogControllerV2;
import com.alibaba.nacos.legacy.adapter.naming.v2.ClientInfoControllerV2;
import com.alibaba.nacos.legacy.adapter.naming.v2.InstanceControllerV2;
import com.alibaba.nacos.legacy.adapter.naming.v2.OperatorControllerV2;
import com.alibaba.nacos.legacy.adapter.naming.v2.ServiceControllerV2;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Explicit registration of the legacy config, naming and core controllers for the server web context.
 *
 * <p>See {@link LegacyAdapterConsoleControllers} for why explicit registration is required. The console list is
 * imported here because the server web context serves both server and console legacy APIs in a merged deployment.
 *
 * @author xiweng.yy
 */
@Configuration(proxyBeanMethods = false)
@Import({LegacyAdapterConsoleControllers.class, CapacityController.class, ClientMetricsController.class,
        CommunicationController.class, ConfigController.class, ConfigOpsController.class,
        com.alibaba.nacos.legacy.adapter.config.HealthController.class, HistoryController.class,
        ListenerController.class, ConfigControllerV2.class, HistoryControllerV2.class, CoreOpsController.class,
        NacosClusterController.class, ServerLoaderController.class, CoreOpsV2Controller.class,
        NacosClusterControllerV2.class, CatalogController.class, ClusterController.class,
        com.alibaba.nacos.legacy.adapter.naming.HealthController.class, InstanceController.class,
        OperatorController.class, ServiceController.class, CatalogControllerV2.class,
        ClientInfoControllerV2.class, com.alibaba.nacos.legacy.adapter.naming.v2.HealthControllerV2.class,
        InstanceControllerV2.class, OperatorControllerV2.class, ServiceControllerV2.class})
public class LegacyAdapterServerWebControllers {
}
