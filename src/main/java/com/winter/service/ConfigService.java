package com.winter.service;

import com.onlyoffice.model.documenteditor.config.editorconfig.Mode;
import com.onlyoffice.model.documenteditor.Config;
import com.onlyoffice.model.documenteditor.config.document.Type;

public interface ConfigService {
    Config createConfig(String fileId, Mode mode, Type type);
}
