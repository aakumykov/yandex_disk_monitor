package com.github.aakumykov.yandex_disk_monitor.enums;

public enum SortingMode {

    NAME_DIRECT {
        public boolean isDirect() {
            return true;
        }
    },

    NAME_REVERSE {
        public boolean isDirect() {
            return false;
        }
    },

    TIME_DIRECT {
        public boolean isDirect() {
            return true;
        }
    },

    TIME_REVERSE {
        public boolean isDirect() {
            return false;
        }
    };

    public abstract boolean isDirect();
}
