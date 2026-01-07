
package com.fotonhanh.model.request;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class ModifyPackageExtrasRequest {

    private List<Long> extraServiceIds;
}