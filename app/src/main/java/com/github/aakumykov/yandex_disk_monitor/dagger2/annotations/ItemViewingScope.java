package com.github.aakumykov.yandex_disk_monitor.dagger2.annotations;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import javax.inject.Scope;

@Scope
@Retention(value = RetentionPolicy.RUNTIME)
public @interface ItemViewingScope {}
