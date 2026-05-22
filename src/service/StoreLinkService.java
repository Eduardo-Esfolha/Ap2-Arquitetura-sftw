package service;

import adapters.DatabaseStorage;
import domain.StoreLink;

public class StoreLinkService extends BaseService {
    public StoreLinkService() {
        this.armazenamento = new DatabaseStorage<>(StoreLink.class);
    }
}
