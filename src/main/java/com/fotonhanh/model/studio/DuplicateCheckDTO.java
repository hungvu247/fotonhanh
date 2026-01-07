package com.fotonhanh.model.studio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DuplicateCheckDTO {
    private boolean nameExists;
    private boolean licenseNumberExists;
    private boolean phoneExists;
    private boolean websiteExists;
    private boolean facebookExists;
    private boolean instagramExists;
    private boolean tiktokExists;
    private boolean mainAddressExists; // matches an existing address somewhere

    // Indexes in request.branches that duplicate existing ones
    @Builder.Default
    private List<Integer> duplicateBranchIndexes = new ArrayList<>();

    public boolean hasAnyDuplicate() {
        return nameExists || licenseNumberExists || phoneExists || websiteExists || facebookExists
                || instagramExists || tiktokExists || mainAddressExists || (duplicateBranchIndexes != null && !duplicateBranchIndexes.isEmpty());
    }
}

