package model;

import java.io.Serializable;

public enum LoanStatus implements Serializable {
    DANG_MUON,  // Đang mượn
    DA_TRA,     // Đã trả
    QUA_HAN     // Quá hạn
}
