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

import com.alibaba.nacos.console.NacosConsole;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;

/**
 * Condition that matches the Nacos console context.
 *
 * <p>Recognised by a controller type that only the console application component-scans, see
 * {@link ConditionOnServerWebContext} for details. The main class check is kept as a fallback.
 *
 * @author xiweng.yy
 */
public class ConditionOnConsoleContext implements Condition {
    /**
     * A controller type that is only component-scanned by the Nacos console application.
     */
    private static final String CONTEXT_MARKER = "com.alibaba.nacos.console.controller.v3.ConsoleServerStateController";

    private static final String MAIN_CLASS = NacosConsole.class.getName();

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
