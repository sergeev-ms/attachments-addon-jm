package com.borets.addon.att.app;

import io.jmix.core.Metadata;
import io.jmix.core.metamodel.model.MetaClass;
import org.springframework.beans.BeanUtils;

import javax.persistence.Id;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

public interface HasAttachments {
    default String getSoftReference() {
        final Class<? extends HasAttachments> aClass = this.getClass();
        final Field idField = Arrays.stream(aClass.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(Id.class))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
        final PropertyDescriptor idDescriptor = BeanUtils.getPropertyDescriptor(aClass, idField.getName());
        final Object idValue;
        if (idDescriptor != null) {
            try {
                idValue = idDescriptor.getReadMethod().invoke(this.getInstance());
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException("Can't invoke getter on ID field", e);
            }

            final Metadata metadata = AppBeans.getBean(Metadata.class);
            final MetaClass metaClass = metadata.getClass(aClass);

            return metaClass.getName() + "-" + idValue.toString();
        } else throw new RuntimeException("Can't get the ID property descriptor");
    }

    Object getInstance();
}
