/*
 * Copyright 1999-2021 Alibaba Group Holding Ltd.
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
import org.springframework.beans.factory.support.AbstractBeanDefinition;

/**
 * Helper to decide whether a bean registry contains a bean of a given class.
 *
 * <p>How a bean definition stores its class differs between Spring Framework generations, so both the class name and
 * a resolved class object are checked.
 *
 * @author nacos
 */
public final class ContextBeanResolver {

    private ContextBeanResolver() {
    }

    /**
     * Whether the registry contains a bean definition whose class has the given name.
     *
     * @param registry  bean registry
     * @param className fully qualified class name
     * @return {@code true} if such a bean definition exists
     */
    public static boolean hasBeanOfClass(ConfigurableListableBeanFactory registry, String className) {
        for (String name : registry.getBeanDefinitionNames()) {
            BeanDefinition definition = registry.getBeanDefinition(name);
            if (className.equals(definition.getBeanClassName())) {
                return true;
            }
            if (definition instanceof AbstractBeanDefinition abstractDefinition && hasResolvedClass(abstractDefinition,
                    className)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasResolvedClass(AbstractBeanDefinition definition, String className) {
        try {
            Object beanClass = definition.getBeanClass();
            return beanClass instanceof Class && className.equals(((Class<?>) beanClass).getName());
        } catch (IllegalStateException ignored) {
            // Bean class is not resolvable yet; the class name check above already handled that case.
            return false;
        }
    }
}
