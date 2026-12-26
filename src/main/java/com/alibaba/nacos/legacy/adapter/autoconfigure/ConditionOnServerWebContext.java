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

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * Condition that matches the Nacos server web context (server or merged deployment).
 *
 * <p>The context is recognised by a controller type that only the server web application component-scans. The
 * previous check, which looked for the main application class in the bean definitions, no longer matches on Spring
 * Framework 7 because the main class bean definition exposes neither a class source nor a bean class name. That
 * check is kept as a fallback for older frameworks.
 *
 * @author xiweng.yy
 */
public class ConditionOnServerWebContext implements Condition {
    /**
     * A service type that is only component-scanned by the Nacos server web application.
     */
    private static final String CONTEXT_MARKER = "com.alibaba.nacos.config.server.service.ConfigOperationService";

    private static final String MAIN_CLASS = "com.alibaba.nacos.NacosServerWebApplication";

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        ConfigurableListableBeanFactory registry = context.getBeanFactory();
        if (registry != null && ContextBeanResolver.hasBeanOfClass(registry, CONTEXT_MARKER)) {
            return true;
        }
        BeanDefinitionRegistry definitionRegistry = context.getRegistry();
        for (String name : definitionRegistry.getBeanDefinitionNames()) {
            BeanDefinition bd = definitionRegistry.getBeanDefinition(name);
            Object source = bd.getSource();
            if (source instanceof Class && MAIN_CLASS.equals(((Class<?>) source).getName())) {
                return true;
            }
            if (MAIN_CLASS.equals(bd.getBeanClassName())) {
                return true;
            }
        }
        return false;
    }
}
