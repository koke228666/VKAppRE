package com.vkontakte.android.api.docs;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class DocsDelete extends ResultlessAPIRequest {
    public DocsDelete(int oid, int did) {
        super("docs.delete");
        param("oid", oid).param("owner_id", oid);
        param("did", did).param("doc_id", did);
    }
}
