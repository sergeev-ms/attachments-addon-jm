package com.borets.addon.att.app;

import com.borets.addon.att.entity.Attachment;
import io.jmix.core.DataManager;
import io.jmix.core.Metadata;
import io.jmix.core.entity.EntityValues;
import io.jmix.core.metamodel.model.MetaClass;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("att_EntityReferenceBean")
public class EntityAttachmentsBean {
    private final Metadata metadata;
    private final DataManager dataManager;

    public EntityAttachmentsBean(Metadata metadata, DataManager dataManager) {
        this.metadata = metadata;
        this.dataManager = dataManager;
    }

    public List<Attachment> loadAttachments(String softReference) {
        return dataManager.load(Attachment.class)
                .query("select e from att_Attachment e where e.entityReference = ?1", softReference)
                .list();
    }

    public String getSoftReference(Object entity) {
        final Object id = EntityValues.getId(entity);
        String result = null;

        if (id != null) {
            final MetaClass metaClass = metadata.getClass(entity.getClass());
            result = metaClass.getName() + "-" + id;
        }
        return result;
    }
}