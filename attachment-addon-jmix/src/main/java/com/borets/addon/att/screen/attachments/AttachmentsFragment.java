package com.borets.addon.att.screen.attachments;

import com.borets.addon.att.app.EntityAttachmentsBean;
import com.borets.addon.att.app.IconProviderHelper;
import com.borets.addon.att.entity.Attachment;
import io.jmix.core.FileRef;
import io.jmix.core.LoadContext;
import io.jmix.core.Metadata;
import io.jmix.core.metamodel.model.MetaClass;
import io.jmix.ui.Notifications;
import io.jmix.ui.action.Action;
import io.jmix.ui.action.BaseAction;
import io.jmix.ui.component.FileMultiUploadField;
import io.jmix.ui.component.Table;
import io.jmix.ui.component.UploadField;
import io.jmix.ui.download.Downloader;
import io.jmix.ui.model.CollectionContainer;
import io.jmix.ui.model.CollectionLoader;
import io.jmix.ui.model.DataContext;
import io.jmix.ui.screen.*;
import io.jmix.ui.upload.TemporaryStorage;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.inject.Named;
import javax.persistence.Id;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

@UiController("att_AttachmentsFragment")
@UiDescriptor("attachments-fragment.xml")
public class AttachmentsFragment extends ScreenFragment {
    @Autowired
    private TemporaryStorage temporaryStorage;
    @Autowired
    private DataContext dataContext;
    @Autowired
    private Metadata metadata;
    @Autowired
    private Notifications notifications;
    @Autowired
    private MessageBundle messageBundle;
    @Autowired
    private Downloader downloader;
    @Autowired
    private EntityAttachmentsBean entityAttachmentsBean;

    @Autowired
    private CollectionContainer<Attachment> attachmentsDc;
    @Autowired
    private CollectionLoader<Attachment> attachmentsDl;

    @Autowired
    private Table<Attachment> attachmentsTable;
    @Named("attachmentsTable.downloadAttachment")
    private BaseAction attachmentsTableDownloadAttachment;
    @Autowired
    private FileMultiUploadField fileMultiUpload;

    private Object entity;

    @Subscribe
    public void onAfterInit(AfterInitEvent event) {
        attachmentsTable.setItemClickAction(attachmentsTableDownloadAttachment);
    }

    @Subscribe(target = Target.PARENT_CONTROLLER)
    public void onBeforeShow(Screen.BeforeShowEvent event) {
        if (getHostController() instanceof StandardEditor<?>) {
            entity = ((StandardEditor<?>) getHostController()).getEditedEntity();
        } else throw new RuntimeException("Host controller must extends StandardEditor");

        attachmentsDl.load();
    }

    @Install(to = "attachmentsDl", target = Target.DATA_LOADER)
    private List<Attachment> attachmentsDlLoadDelegate(LoadContext<Attachment> loadContext) {
        return entityAttachmentsBean.loadAttachments(getSoftReference(entity));
    }

    @Subscribe("fileMultiUpload")
    public void onFileMultiUploadQueueUploadComplete(FileMultiUploadField.QueueUploadCompleteEvent event) {
        fileMultiUpload.getUploadsMap().forEach((fileId, fileName) -> {
            FileRef fileRef = temporaryStorage.putFileIntoStorage(fileId, fileName);
            final Attachment attachment = dataContext.create(Attachment.class);
            attachment.setFile(fileRef);
            attachment.setEntityReference(getSoftReference(entity));

            attachmentsDc.getMutableItems().add(attachment);
        });
        final String description = String.join("\n", fileMultiUpload.getUploadsMap().values());
        notifications.create(Notifications.NotificationType.TRAY)
                .withCaption(messageBundle.getMessage("completeNotificationCaption"))
                .withDescription(description)
                .show();
        fileMultiUpload.clearUploads();
    }

    @Subscribe("fileMultiUpload")
    public void onFileMultiUploadFileUploadError(UploadField.FileUploadErrorEvent event) {
        notifications.create(Notifications.NotificationType.WARNING)
                .withCaption(messageBundle.getMessage("errorNotificationCaption"))
                .withDescription(ExceptionUtils.getStackTrace(event.getCause()))
                .show();
    }

    @Subscribe("attachmentsTable.downloadAttachment")
    public void onAttachmentsTableDownloadAttachment(Action.ActionPerformedEvent event) {
        final Attachment attachment = attachmentsTable.getSingleSelected();
        if (attachment != null) {
            downloader.download(attachment.getFile());
        }
    }

    @Install(to = "attachmentsTable", subject = "iconProvider")
    private String attachmentsTableIconProvider(Attachment attachment) {
        return IconProviderHelper.getIcon(attachment.getExtension()).source();
    }

    protected String getSoftReference(Object editedEntity) {
        final Class<?> entityClass = editedEntity.getClass();

        final Field idField = Arrays.stream(entityClass.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(Id.class))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
        final PropertyDescriptor idDescriptor = BeanUtils.getPropertyDescriptor(entityClass, idField.getName());
        final Object idValue;
        if (idDescriptor != null) {
            try {
                idValue = idDescriptor.getReadMethod().invoke(editedEntity);
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException("Can't invoke getter on ID field", e);
            }

            final MetaClass metaClass = metadata.getClass(editedEntity.getClass());

            return metaClass.getName() + "-" + idValue.toString();
        } else throw new RuntimeException("Can't get the ID property descriptor");
    }

}