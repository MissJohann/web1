-- 添加审核状态字段到projects表
ALTER TABLE projects
ADD COLUMN audit_status VARCHAR(20) DEFAULT '未审核';

-- 为现有记录设置默认值
UPDATE projects
SET audit_status = '未审核'
WHERE audit_status IS NULL;