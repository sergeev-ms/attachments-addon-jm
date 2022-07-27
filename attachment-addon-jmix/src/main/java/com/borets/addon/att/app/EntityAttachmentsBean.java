package com.borets.addon.att.app;

import com.borets.addon.att.app.entity.Attachment;
import io.jmix.core.DataManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("att_EntityReferenceBean")
public class EntityAttachmentsBean {
    @Autowired
    private DataManager dataManager;

    public List<Attachment> loadAttachments(HasAttachments hasAttachments) {
        return dataManager.load(Attachment.class)
                .query("select e from att_Attachment e where e.entityReference = ?1", hasAttachments.getSoftReference())
                .list();
    }
}