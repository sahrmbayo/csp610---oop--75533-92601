module smartlib.modern {
    requires java.base;
    requires java.logging;

    exports smartlib.domain.records;
    exports smartlib.domain.sealed;
    exports smartlib.domain;
    exports smartlib.service;
    exports smartlib.pattern;
}
