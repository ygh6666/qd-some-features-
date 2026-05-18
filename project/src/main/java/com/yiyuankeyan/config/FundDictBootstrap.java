package com.yiyuankeyan.config;

import com.yiyuankeyan.domain.entity.SysDictData;
import com.yiyuankeyan.domain.entity.SysDictType;
import com.yiyuankeyan.repository.SysDictDataRepository;
import com.yiyuankeyan.repository.SysDictTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FundDictBootstrap implements ApplicationRunner {

    private static final String FUND_SUBJECT_CODE = "fund_subject";
    private static final String FUND_EXPENSE_CATEGORY_CODE = "fund_expense_category";
    private static final List<DictSeed> FUND_SUBJECT_SEEDS = List.of(
            new DictSeed("设备费", "equipment", 1),
            new DictSeed("材料费", "material", 2),
            new DictSeed("测试化验加工费", "test", 3),
            new DictSeed("燃料动力费", "fuel", 4),
            new DictSeed("差旅费", "travel", 5),
            new DictSeed("会议费", "conference", 6),
            new DictSeed("国际合作与交流费", "cooperation", 7),
            new DictSeed("出版/文献/信息传播/知识产权事务费", "publication", 8),
            new DictSeed("劳务费", "labor", 9),
            new DictSeed("专家咨询费", "expert", 10),
            new DictSeed("间接费用", "indirect", 11),
            new DictSeed("其他支出", "other", 12)
    );

    private final SysDictTypeRepository sysDictTypeRepository;
    private final SysDictDataRepository sysDictDataRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        ensureFundSubject();
        migrateLegacyExpenseCategoryDict();
    }

    private void ensureFundSubject() {
        SysDictType type = ensureType(FUND_SUBJECT_CODE, "经费科目", "预算科目分类");
        Map<String, SysDictData> existingByValue = sysDictDataRepository.findByDictTypeIdAndDeletedFalseOrderBySortAscIdAsc(type.getId()).stream()
                .filter(item -> StringUtils.hasText(item.getValue()))
                .collect(Collectors.toMap(SysDictData::getValue, Function.identity(), (a, b) -> a));

        for (DictSeed seed : FUND_SUBJECT_SEEDS) {
            SysDictData data = existingByValue.get(seed.value());
            if (data == null) {
                data = new SysDictData();
                data.setDictTypeId(type.getId());
                data.setValue(seed.value());
                data.setLabel(seed.label());
                data.setSort(seed.sort());
                data.setStatus(1);
                data.setDeleted(false);
                sysDictDataRepository.save(data);
                continue;
            }
            boolean dirty = false;
            if (!seed.label().equals(data.getLabel())) {
                data.setLabel(seed.label());
                dirty = true;
            }
            if (!Integer.valueOf(seed.sort()).equals(data.getSort())) {
                data.setSort(seed.sort());
                dirty = true;
            }
            if (!Integer.valueOf(1).equals(data.getStatus())) {
                data.setStatus(1);
                dirty = true;
            }
            if (Boolean.TRUE.equals(data.getDeleted())) {
                data.setDeleted(false);
                dirty = true;
            }
            if (dirty) {
                sysDictDataRepository.save(data);
            }
        }
    }

    private void migrateLegacyExpenseCategoryDict() {
        Optional<SysDictType> legacy = sysDictTypeRepository.findByCodeAndDeletedFalse(FUND_EXPENSE_CATEGORY_CODE);
        if (legacy.isEmpty()) {
            return;
        }
        SysDictType legacyType = legacy.get();
        if (!StringUtils.hasText(legacyType.getRemark()) || !legacyType.getRemark().contains("fund_subject")) {
            legacyType.setRemark("兼容旧经费支出字典，已切换到 fund_subject");
            sysDictTypeRepository.save(legacyType);
        }
    }

    private SysDictType ensureType(String code, String name, String remark) {
        return sysDictTypeRepository.findByCodeAndDeletedFalse(code)
                .map(type -> {
                    boolean dirty = false;
                    if (!name.equals(type.getName())) {
                        type.setName(name);
                        dirty = true;
                    }
                    if (type.getStatus() == null || type.getStatus() != 1) {
                        type.setStatus(1);
                        dirty = true;
                    }
                    if (!remark.equals(type.getRemark())) {
                        type.setRemark(remark);
                        dirty = true;
                    }
                    if (Boolean.TRUE.equals(type.getDeleted())) {
                        type.setDeleted(false);
                        dirty = true;
                    }
                    return dirty ? sysDictTypeRepository.save(type) : type;
                })
                .orElseGet(() -> {
                    SysDictType type = new SysDictType();
                    type.setCode(code);
                    type.setName(name);
                    type.setStatus(1);
                    type.setRemark(remark);
                    type.setDeleted(false);
                    return sysDictTypeRepository.save(type);
                });
    }

    private record DictSeed(String label, String value, int sort) {
    }
}
