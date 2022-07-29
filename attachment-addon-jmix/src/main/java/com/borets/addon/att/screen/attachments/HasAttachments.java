package com.borets.addon.att.screen.attachments;

import io.jmix.ui.Fragments;
import io.jmix.ui.component.ComponentContainer;
import io.jmix.ui.screen.Extensions;
import io.jmix.ui.screen.Screen;
import io.jmix.ui.screen.StandardEditor;
import io.jmix.ui.screen.Subscribe;
import org.springframework.context.ApplicationContext;

public interface HasAttachments {



    @Subscribe
    default void initAttachmentsFragment(Screen.InitEvent event) {

        if (!(event.getSource() instanceof StandardEditor)) {
            throw new RuntimeException("Designed only to use with StandardEditor");
        }

        ApplicationContext applicationContext = Extensions.getApplicationContext(event.getSource());
        final Fragments fragments = applicationContext.getBean(Fragments.class);
        final AttachmentsFragment attachmentsFragment = fragments.create(event.getSource(), AttachmentsFragment.class);

        getAttachmentComponentContainer().add(attachmentsFragment.getFragment());

    }


    ComponentContainer getAttachmentComponentContainer();

}
