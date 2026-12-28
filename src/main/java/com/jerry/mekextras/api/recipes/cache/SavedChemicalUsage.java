package com.jerry.mekextras.api.recipes.cache;

/**
 * 允许配方监视器在恢复加工进度时一并恢复化学品用量，避免通用监视器直接依赖可选模组的配方类。
 */
public interface SavedChemicalUsage {

    /**
     * 在恢复已有进度后调用，使首次计算剩余消耗时计入存档或升级前已经扣除的用量。
     *
     * @param chemicalUsedSoFar 配方保存到对应工位的累计消耗倍率，单位与该配方的用量回调一致
     */
    void loadSavedUsageSoFar(long chemicalUsedSoFar);
}
