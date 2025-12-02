-- RuoYi 系统 PostgreSQL 数据库脚本
-- 适用于 PostgreSQL 9.2+

-- 创建数据库（如果需要）
-- CREATE DATABASE ruoyi;

-- 连接到 ruoyi 数据库后执行以下脚本

-- 删除现有表（如果存在）
DROP TABLE IF EXISTS sys_config;
DROP TABLE IF EXISTS sys_dept;
DROP TABLE IF EXISTS sys_dict_data;
DROP TABLE IF EXISTS sys_dict_type;
DROP TABLE IF EXISTS sys_job;
DROP TABLE IF EXISTS sys_job_log;
DROP TABLE IF EXISTS sys_logininfor;
DROP TABLE IF EXISTS sys_menu;
DROP TABLE IF EXISTS sys_notice;
DROP TABLE IF EXISTS sys_oper_log;
DROP TABLE IF EXISTS sys_post;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_role_dept;
DROP TABLE IF EXISTS sys_role_menu;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_user_post;
DROP TABLE IF EXISTS sys_user_role;

-- 业务表：卫星数据（BBOX 方案）
DROP TABLE IF EXISTS dps_dataset;

-- ----------------------------
-- 1、参数配置表
-- ----------------------------
CREATE TABLE sys_config (
    config_id SERIAL PRIMARY KEY,
    config_name VARCHAR(100) DEFAULT '',
    config_key VARCHAR(100) DEFAULT '',
    config_value VARCHAR(500) DEFAULT '',
    config_type CHAR(1) DEFAULT 'N',
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL
);

COMMENT ON TABLE sys_config IS '参数配置表';
COMMENT ON COLUMN sys_config.config_id IS '参数主键';
COMMENT ON COLUMN sys_config.config_name IS '参数名称';
COMMENT ON COLUMN sys_config.config_key IS '参数键名';
COMMENT ON COLUMN sys_config.config_value IS '参数键值';
COMMENT ON COLUMN sys_config.config_type IS '系统内置（Y是 N否）';
COMMENT ON COLUMN sys_config.create_by IS '创建者';
COMMENT ON COLUMN sys_config.create_time IS '创建时间';
COMMENT ON COLUMN sys_config.update_by IS '更新者';
COMMENT ON COLUMN sys_config.update_time IS '更新时间';
COMMENT ON COLUMN sys_config.remark IS '备注';

-- ----------------------------
-- 2、部门表
-- ----------------------------
CREATE TABLE sys_dept (
    dept_id SERIAL PRIMARY KEY,
    parent_id BIGINT DEFAULT 0,
    ancestors VARCHAR(50) DEFAULT '',
    dept_name VARCHAR(30) DEFAULT '',
    order_num INTEGER DEFAULT 0,
    leader VARCHAR(20) DEFAULT NULL,
    phone VARCHAR(11) DEFAULT NULL,
    email VARCHAR(50) DEFAULT NULL,
    status CHAR(1) DEFAULT '0',
    del_flag CHAR(1) DEFAULT '0',
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP
);

COMMENT ON TABLE sys_dept IS '部门表';
COMMENT ON COLUMN sys_dept.dept_id IS '部门id';
COMMENT ON COLUMN sys_dept.parent_id IS '父部门id';
COMMENT ON COLUMN sys_dept.ancestors IS '祖级列表';
COMMENT ON COLUMN sys_dept.dept_name IS '部门名称';
COMMENT ON COLUMN sys_dept.order_num IS '显示顺序';
COMMENT ON COLUMN sys_dept.leader IS '负责人';
COMMENT ON COLUMN sys_dept.phone IS '联系电话';
COMMENT ON COLUMN sys_dept.email IS '邮箱';
COMMENT ON COLUMN sys_dept.status IS '部门状态（0正常 1停用）';
COMMENT ON COLUMN sys_dept.del_flag IS '删除标志（0代表存在 2代表删除）';
COMMENT ON COLUMN sys_dept.create_by IS '创建者';
COMMENT ON COLUMN sys_dept.create_time IS '创建时间';
COMMENT ON COLUMN sys_dept.update_by IS '更新者';
COMMENT ON COLUMN sys_dept.update_time IS '更新时间';

-- ----------------------------
-- 3、字典数据表
-- ----------------------------
CREATE TABLE sys_dict_data (
    dict_code SERIAL PRIMARY KEY,
    dict_sort INTEGER DEFAULT 0,
    dict_label VARCHAR(100) DEFAULT '',
    dict_value VARCHAR(100) DEFAULT '',
    dict_type VARCHAR(100) DEFAULT '',
    css_class VARCHAR(100) DEFAULT NULL,
    list_class VARCHAR(100) DEFAULT NULL,
    is_default CHAR(1) DEFAULT 'N',
    status CHAR(1) DEFAULT '0',
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL
);

COMMENT ON TABLE sys_dict_data IS '字典数据表';
COMMENT ON COLUMN sys_dict_data.dict_code IS '字典编码';
COMMENT ON COLUMN sys_dict_data.dict_sort IS '字典排序';
COMMENT ON COLUMN sys_dict_data.dict_label IS '字典标签';
COMMENT ON COLUMN sys_dict_data.dict_value IS '字典键值';
COMMENT ON COLUMN sys_dict_data.dict_type IS '字典类型';
COMMENT ON COLUMN sys_dict_data.css_class IS '样式属性（其他样式扩展）';
COMMENT ON COLUMN sys_dict_data.list_class IS '表格回显样式';
COMMENT ON COLUMN sys_dict_data.is_default IS '是否默认（Y是 N否）';
COMMENT ON COLUMN sys_dict_data.status IS '状态（0正常 1停用）';
COMMENT ON COLUMN sys_dict_data.create_by IS '创建者';
COMMENT ON COLUMN sys_dict_data.create_time IS '创建时间';
COMMENT ON COLUMN sys_dict_data.update_by IS '更新者';
COMMENT ON COLUMN sys_dict_data.update_time IS '更新时间';
COMMENT ON COLUMN sys_dict_data.remark IS '备注';

-- ----------------------------
-- 4、字典类型表
-- ----------------------------
CREATE TABLE sys_dict_type (
    dict_id SERIAL PRIMARY KEY,
    dict_name VARCHAR(100) DEFAULT '',
    dict_type VARCHAR(100) DEFAULT '',
    status CHAR(1) DEFAULT '0',
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL
);

COMMENT ON TABLE sys_dict_type IS '字典类型表';
COMMENT ON COLUMN sys_dict_type.dict_id IS '字典主键';
COMMENT ON COLUMN sys_dict_type.dict_name IS '字典名称';
COMMENT ON COLUMN sys_dict_type.dict_type IS '字典类型';
COMMENT ON COLUMN sys_dict_type.status IS '状态（0正常 1停用）';
COMMENT ON COLUMN sys_dict_type.create_by IS '创建者';
COMMENT ON COLUMN sys_dict_type.create_time IS '创建时间';
COMMENT ON COLUMN sys_dict_type.update_by IS '更新者';
COMMENT ON COLUMN sys_dict_type.update_time IS '更新时间';
COMMENT ON COLUMN sys_dict_type.remark IS '备注';

-- ----------------------------
-- 5、定时任务调度表
-- ----------------------------
CREATE TABLE sys_job (
    job_id SERIAL PRIMARY KEY,
    job_name VARCHAR(64) DEFAULT '',
    job_group VARCHAR(64) DEFAULT 'DEFAULT',
    invoke_target VARCHAR(500) NOT NULL,
    cron_expression VARCHAR(255) DEFAULT '',
    misfire_policy VARCHAR(20) DEFAULT '3',
    concurrent CHAR(1) DEFAULT '1',
    status CHAR(1) DEFAULT '0',
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(500) DEFAULT ''
);

COMMENT ON TABLE sys_job IS '定时任务调度表';
COMMENT ON COLUMN sys_job.job_id IS '任务ID';
COMMENT ON COLUMN sys_job.job_name IS '任务名称';
COMMENT ON COLUMN sys_job.job_group IS '任务组名';
COMMENT ON COLUMN sys_job.invoke_target IS '调用目标字符串';
COMMENT ON COLUMN sys_job.cron_expression IS 'cron执行表达式';
COMMENT ON COLUMN sys_job.misfire_policy IS '计划执行错误策略（1立即执行 2执行一次 3放弃执行）';
COMMENT ON COLUMN sys_job.concurrent IS '是否并发执行（0允许 1禁止）';
COMMENT ON COLUMN sys_job.status IS '状态（0正常 1暂停）';
COMMENT ON COLUMN sys_job.create_by IS '创建者';
COMMENT ON COLUMN sys_job.create_time IS '创建时间';
COMMENT ON COLUMN sys_job.update_by IS '更新者';
COMMENT ON COLUMN sys_job.update_time IS '更新时间';
COMMENT ON COLUMN sys_job.remark IS '备注信息';

-- ----------------------------
-- 6、定时任务调度日志表
-- ----------------------------
CREATE TABLE sys_job_log (
    job_log_id SERIAL PRIMARY KEY,
    job_name VARCHAR(64) NOT NULL,
    job_group VARCHAR(64) NOT NULL,
    invoke_target VARCHAR(500) NOT NULL,
    job_message VARCHAR(500) DEFAULT NULL,
    status CHAR(1) DEFAULT '0',
    exception_info VARCHAR(2000) DEFAULT '',
    create_time TIMESTAMP
);

COMMENT ON TABLE sys_job_log IS '定时任务调度日志表';
COMMENT ON COLUMN sys_job_log.job_log_id IS '任务日志ID';
COMMENT ON COLUMN sys_job_log.job_name IS '任务名称';
COMMENT ON COLUMN sys_job_log.job_group IS '任务组名';
COMMENT ON COLUMN sys_job_log.invoke_target IS '调用目标字符串';
COMMENT ON COLUMN sys_job_log.job_message IS '日志信息';
COMMENT ON COLUMN sys_job_log.status IS '执行状态（0正常 1失败）';
COMMENT ON COLUMN sys_job_log.exception_info IS '异常信息';
COMMENT ON COLUMN sys_job_log.create_time IS '创建时间';

-- ----------------------------
-- 7、系统访问记录
-- ----------------------------
CREATE TABLE sys_logininfor (
    info_id SERIAL PRIMARY KEY,
    user_name VARCHAR(50) DEFAULT '',
    ipaddr VARCHAR(128) DEFAULT '',
    login_location VARCHAR(255) DEFAULT '',
    browser VARCHAR(50) DEFAULT '',
    os VARCHAR(50) DEFAULT '',
    status CHAR(1) DEFAULT '0',
    msg VARCHAR(255) DEFAULT '',
    login_time TIMESTAMP
);

COMMENT ON TABLE sys_logininfor IS '系统访问记录';
COMMENT ON COLUMN sys_logininfor.info_id IS '访问ID';
COMMENT ON COLUMN sys_logininfor.user_name IS '用户账号';
COMMENT ON COLUMN sys_logininfor.ipaddr IS '登录IP地址';
COMMENT ON COLUMN sys_logininfor.login_location IS '登录地点';
COMMENT ON COLUMN sys_logininfor.browser IS '浏览器类型';
COMMENT ON COLUMN sys_logininfor.os IS '操作系统';
COMMENT ON COLUMN sys_logininfor.status IS '登录状态（0成功 1失败）';
COMMENT ON COLUMN sys_logininfor.msg IS '提示消息';
COMMENT ON COLUMN sys_logininfor.login_time IS '访问时间';

-- ----------------------------
-- 8、菜单权限表
-- ----------------------------
CREATE TABLE sys_menu (
    menu_id SERIAL PRIMARY KEY,
    menu_name VARCHAR(50) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    order_num INTEGER DEFAULT 0,
    path VARCHAR(200) DEFAULT '',
    component VARCHAR(255) DEFAULT NULL,
    is_frame INTEGER DEFAULT 1,
    is_cache INTEGER DEFAULT 0,
    menu_type CHAR(1) DEFAULT '',
    visible CHAR(1) DEFAULT '0',
    status CHAR(1) DEFAULT '0',
    perms VARCHAR(100) DEFAULT NULL,
    icon VARCHAR(100) DEFAULT '#',
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(500) DEFAULT ''
);

COMMENT ON TABLE sys_menu IS '菜单权限表';
COMMENT ON COLUMN sys_menu.menu_id IS '菜单ID';
COMMENT ON COLUMN sys_menu.menu_name IS '菜单名称';
COMMENT ON COLUMN sys_menu.parent_id IS '父菜单ID';
COMMENT ON COLUMN sys_menu.order_num IS '显示顺序';
COMMENT ON COLUMN sys_menu.path IS '路由地址';
COMMENT ON COLUMN sys_menu.component IS '组件路径';
COMMENT ON COLUMN sys_menu.is_frame IS '是否为外链（0是 1否）';
COMMENT ON COLUMN sys_menu.is_cache IS '是否缓存（0缓存 1不缓存）';
COMMENT ON COLUMN sys_menu.menu_type IS '菜单类型（M目录 C菜单 F按钮）';
COMMENT ON COLUMN sys_menu.visible IS '菜单状态（0显示 1隐藏）';
COMMENT ON COLUMN sys_menu.status IS '菜单状态（0正常 1停用）';
COMMENT ON COLUMN sys_menu.perms IS '权限标识';
COMMENT ON COLUMN sys_menu.icon IS '菜单图标';
COMMENT ON COLUMN sys_menu.create_by IS '创建者';
COMMENT ON COLUMN sys_menu.create_time IS '创建时间';
COMMENT ON COLUMN sys_menu.update_by IS '更新者';
COMMENT ON COLUMN sys_menu.update_time IS '更新时间';
COMMENT ON COLUMN sys_menu.remark IS '备注';

-- ----------------------------
-- 9、通知公告表
-- ----------------------------
CREATE TABLE sys_notice (
    notice_id SERIAL PRIMARY KEY,
    notice_title VARCHAR(50) NOT NULL,
    notice_type CHAR(1) NOT NULL,
    notice_content TEXT,
    status CHAR(1) DEFAULT '0',
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(255) DEFAULT NULL
);

COMMENT ON TABLE sys_notice IS '通知公告表';
COMMENT ON COLUMN sys_notice.notice_id IS '公告ID';
COMMENT ON COLUMN sys_notice.notice_title IS '公告标题';
COMMENT ON COLUMN sys_notice.notice_type IS '公告类型（1通知 2公告）';
COMMENT ON COLUMN sys_notice.notice_content IS '公告内容';
COMMENT ON COLUMN sys_notice.status IS '公告状态（0正常 1关闭）';
COMMENT ON COLUMN sys_notice.create_by IS '创建者';
COMMENT ON COLUMN sys_notice.create_time IS '创建时间';
COMMENT ON COLUMN sys_notice.update_by IS '更新者';
COMMENT ON COLUMN sys_notice.update_time IS '更新时间';
COMMENT ON COLUMN sys_notice.remark IS '备注';

-- ----------------------------
-- 10、操作日志记录
-- ----------------------------
CREATE TABLE sys_oper_log (
    oper_id SERIAL PRIMARY KEY,
    title VARCHAR(50) DEFAULT '',
    business_type INTEGER DEFAULT 0,
    method VARCHAR(100) DEFAULT '',
    request_method VARCHAR(10) DEFAULT '',
    operator_type INTEGER DEFAULT 0,
    oper_name VARCHAR(50) DEFAULT '',
    dept_name VARCHAR(50) DEFAULT '',
    oper_url VARCHAR(255) DEFAULT '',
    oper_ip VARCHAR(128) DEFAULT '',
    oper_location VARCHAR(255) DEFAULT '',
    oper_param VARCHAR(2000) DEFAULT '',
    json_result VARCHAR(2000) DEFAULT '',
    status INTEGER DEFAULT 0,
    error_msg VARCHAR(2000) DEFAULT '',
    oper_time TIMESTAMP
);

COMMENT ON TABLE sys_oper_log IS '操作日志记录';
COMMENT ON COLUMN sys_oper_log.oper_id IS '日志主键';
COMMENT ON COLUMN sys_oper_log.title IS '模块标题';
COMMENT ON COLUMN sys_oper_log.business_type IS '业务类型（0其它 1新增 2修改 3删除）';
COMMENT ON COLUMN sys_oper_log.method IS '方法名称';
COMMENT ON COLUMN sys_oper_log.request_method IS '请求方式';
COMMENT ON COLUMN sys_oper_log.operator_type IS '操作类别（0其它 1后台用户 2手机端用户）';
COMMENT ON COLUMN sys_oper_log.oper_name IS '操作人员';
COMMENT ON COLUMN sys_oper_log.dept_name IS '部门名称';
COMMENT ON COLUMN sys_oper_log.oper_url IS '请求URL';
COMMENT ON COLUMN sys_oper_log.oper_ip IS '主机地址';
COMMENT ON COLUMN sys_oper_log.oper_location IS '操作地点';
COMMENT ON COLUMN sys_oper_log.oper_param IS '请求参数';
COMMENT ON COLUMN sys_oper_log.json_result IS '返回参数';
COMMENT ON COLUMN sys_oper_log.status IS '操作状态（0正常 1异常）';
COMMENT ON COLUMN sys_oper_log.error_msg IS '错误消息';
COMMENT ON COLUMN sys_oper_log.oper_time IS '操作时间';

-- ----------------------------
-- 11、岗位信息表
-- ----------------------------
CREATE TABLE sys_post (
    post_id SERIAL PRIMARY KEY,
    post_code VARCHAR(64) NOT NULL,
    post_name VARCHAR(50) NOT NULL,
    post_sort INTEGER NOT NULL,
    status CHAR(1) NOT NULL,
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL
);

COMMENT ON TABLE sys_post IS '岗位信息表';
COMMENT ON COLUMN sys_post.post_id IS '岗位ID';
COMMENT ON COLUMN sys_post.post_code IS '岗位编码';
COMMENT ON COLUMN sys_post.post_name IS '岗位名称';
COMMENT ON COLUMN sys_post.post_sort IS '显示顺序';
COMMENT ON COLUMN sys_post.status IS '状态（0正常 1停用）';
COMMENT ON COLUMN sys_post.create_by IS '创建者';
COMMENT ON COLUMN sys_post.create_time IS '创建时间';
COMMENT ON COLUMN sys_post.update_by IS '更新者';
COMMENT ON COLUMN sys_post.update_time IS '更新时间';
COMMENT ON COLUMN sys_post.remark IS '备注';

-- ----------------------------
-- 12、角色信息表
-- ----------------------------
CREATE TABLE sys_role (
    role_id SERIAL PRIMARY KEY,
    role_name VARCHAR(30) NOT NULL,
    role_key VARCHAR(100) NOT NULL,
    role_sort INTEGER NOT NULL,
    data_scope CHAR(1) DEFAULT '1',
    menu_check_strictly BOOLEAN DEFAULT TRUE,
    dept_check_strictly BOOLEAN DEFAULT TRUE,
    status CHAR(1) NOT NULL,
    del_flag CHAR(1) DEFAULT '0',
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL
);

COMMENT ON TABLE sys_role IS '角色信息表';
COMMENT ON COLUMN sys_role.role_id IS '角色ID';
COMMENT ON COLUMN sys_role.role_name IS '角色名称';
COMMENT ON COLUMN sys_role.role_key IS '角色权限字符串';
COMMENT ON COLUMN sys_role.role_sort IS '显示顺序';
COMMENT ON COLUMN sys_role.data_scope IS '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）';
COMMENT ON COLUMN sys_role.menu_check_strictly IS '菜单树选择项是否关联显示';
COMMENT ON COLUMN sys_role.dept_check_strictly IS '部门树选择项是否关联显示';
COMMENT ON COLUMN sys_role.status IS '角色状态（0正常 1停用）';
COMMENT ON COLUMN sys_role.del_flag IS '删除标志（0代表存在 2代表删除）';
COMMENT ON COLUMN sys_role.create_by IS '创建者';
COMMENT ON COLUMN sys_role.create_time IS '创建时间';
COMMENT ON COLUMN sys_role.update_by IS '更新者';
COMMENT ON COLUMN sys_role.update_time IS '更新时间';
COMMENT ON COLUMN sys_role.remark IS '备注';

-- ----------------------------
-- 13、角色和部门关联表
-- ----------------------------
CREATE TABLE sys_role_dept (
    role_id BIGINT NOT NULL,
    dept_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, dept_id)
);

COMMENT ON TABLE sys_role_dept IS '角色和部门关联表';
COMMENT ON COLUMN sys_role_dept.role_id IS '角色ID';
COMMENT ON COLUMN sys_role_dept.dept_id IS '部门ID';

-- ----------------------------
-- 14、角色和菜单关联表
-- ----------------------------
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
);

COMMENT ON TABLE sys_role_menu IS '角色和菜单关联表';
COMMENT ON COLUMN sys_role_menu.role_id IS '角色ID';
COMMENT ON COLUMN sys_role_menu.menu_id IS '菜单ID';

-- ----------------------------
-- 15、用户信息表
-- ----------------------------
CREATE TABLE sys_user (
    user_id SERIAL PRIMARY KEY,
    dept_id BIGINT DEFAULT NULL,
    user_name VARCHAR(30) NOT NULL,
    nick_name VARCHAR(30) NOT NULL,
    user_type VARCHAR(2) DEFAULT '00',
    email VARCHAR(50) DEFAULT '',
    phonenumber VARCHAR(11) DEFAULT '',
    sex CHAR(1) DEFAULT '0',
    avatar VARCHAR(100) DEFAULT '',
    password VARCHAR(100) DEFAULT '',
    status CHAR(1) DEFAULT '0',
    del_flag CHAR(1) DEFAULT '0',
    login_ip VARCHAR(128) DEFAULT '',
    login_date TIMESTAMP,
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL
);

COMMENT ON TABLE sys_user IS '用户信息表';
COMMENT ON COLUMN sys_user.user_id IS '用户ID';
COMMENT ON COLUMN sys_user.dept_id IS '部门ID';
COMMENT ON COLUMN sys_user.user_name IS '用户账号';
COMMENT ON COLUMN sys_user.nick_name IS '用户昵称';
COMMENT ON COLUMN sys_user.user_type IS '用户类型（00系统用户）';
COMMENT ON COLUMN sys_user.email IS '用户邮箱';
COMMENT ON COLUMN sys_user.phonenumber IS '手机号码';
COMMENT ON COLUMN sys_user.sex IS '用户性别（0男 1女 2未知）';
COMMENT ON COLUMN sys_user.avatar IS '头像地址';
COMMENT ON COLUMN sys_user.password IS '密码';
COMMENT ON COLUMN sys_user.status IS '帐号状态（0正常 1停用）';
COMMENT ON COLUMN sys_user.del_flag IS '删除标志（0代表存在 2代表删除）';
COMMENT ON COLUMN sys_user.login_ip IS '最后登录IP';
COMMENT ON COLUMN sys_user.login_date IS '最后登录时间';
COMMENT ON COLUMN sys_user.create_by IS '创建者';
COMMENT ON COLUMN sys_user.create_time IS '创建时间';
COMMENT ON COLUMN sys_user.update_by IS '更新者';
COMMENT ON COLUMN sys_user.update_time IS '更新时间';
COMMENT ON COLUMN sys_user.remark IS '备注';

-- ----------------------------
-- 16、用户与岗位关联表
-- ----------------------------
CREATE TABLE sys_user_post (
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, post_id)
);

COMMENT ON TABLE sys_user_post IS '用户与岗位关联表';
COMMENT ON COLUMN sys_user_post.user_id IS '用户ID';
COMMENT ON COLUMN sys_user_post.post_id IS '岗位ID';

-- ----------------------------
-- 17、用户和角色关联表
-- ----------------------------
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
);

COMMENT ON TABLE sys_user_role IS '用户和角色关联表';
COMMENT ON COLUMN sys_user_role.user_id IS '用户ID';
COMMENT ON COLUMN sys_user_role.role_id IS '角色ID';

-- 初始化数据
-- 初始化-部门表数据
INSERT INTO sys_dept VALUES (100, 0,   '0',          '若依科技',   0, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (101, 100, '0,100',      '深圳总公司', 1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (102, 100, '0,100',      '长沙分公司', 2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (103, 101, '0,100,101',  '研发部门',   1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (104, 101, '0,100,101',  '市场部门',   2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (105, 101, '0,100,101',  '测试部门',   3, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (106, 101, '0,100,101',  '财务部门',   4, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (107, 101, '0,100,101',  '运维部门',   5, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (108, 102, '0,100,102',  '市场部门',   1, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO sys_dept VALUES (109, 102, '0,100,102',  '财务部门',   2, '若依', '15888888888', 'ry@qq.com', '0', '0', 'admin', NOW(), '', NULL);

-- 初始化-用户信息表数据
INSERT INTO sys_user VALUES (1, 103, 'admin', '若依', '00', 'ry@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', NOW(), 'admin', NOW(), '', NULL, '管理员');
INSERT INTO sys_user VALUES (2, 105, 'ry',    '若依', '00', 'ry@qq.com',  '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', NOW(), 'admin', NOW(), '', NULL, '测试员');

-- 初始化-岗位信息表数据
INSERT INTO sys_post VALUES (1, 'ceo',  '董事长',    1, '0', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_post VALUES (2, 'se',   '项目经理',  2, '0', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_post VALUES (3, 'hr',   '人力资源',  3, '0', 'admin', NOW(), '', NULL, '');
INSERT INTO sys_post VALUES (4, 'user', '普通员工',  4, '0', 'admin', NOW(), '', NULL, '');

-- 初始化-角色信息表数据
INSERT INTO sys_role VALUES (1, '超级管理员',  'admin',  1, 1, TRUE,  TRUE, '0', '0', 'admin', NOW(), '', NULL, '超级管理员');
INSERT INTO sys_role VALUES (2, '普通角色',    'common', 2, 2, TRUE,  TRUE, '0', '0', 'admin', NOW(), '', NULL, '普通角色');

-- 初始化-菜单信息表数据
INSERT INTO sys_menu VALUES (1,   '系统管理', '0', '1', 'system',           NULL, 1, 0, 'M', '0', '0', '', 'system',   'admin', NOW(), '', NULL, '系统管理目录');
INSERT INTO sys_menu VALUES (2,   '系统监控', '0', '2', 'monitor',          NULL, 1, 0, 'M', '0', '0', '', 'monitor',  'admin', NOW(), '', NULL, '系统监控目录');
INSERT INTO sys_menu VALUES (3,   '系统工具', '0', '3', 'tool',             NULL, 1, 0, 'M', '0', '0', '', 'tool',     'admin', NOW(), '', NULL, '系统工具目录');
INSERT INTO sys_menu VALUES (100, '用户管理', '1', '1', 'user',             'system/user/index',       1, 0, 'C', '0', '0', 'system:user:list',        'user',          'admin', NOW(), '', NULL, '用户管理菜单');
INSERT INTO sys_menu VALUES (101, '角色管理', '1', '2', 'role',             'system/role/index',       1, 0, 'C', '0', '0', 'system:role:list',        'peoples',       'admin', NOW(), '', NULL, '角色管理菜单');
INSERT INTO sys_menu VALUES (102, '菜单管理', '1', '3', 'menu',             'system/menu/index',       1, 0, 'C', '0', '0', 'system:menu:list',        'tree-table',    'admin', NOW(), '', NULL, '菜单管理菜单');
INSERT INTO sys_menu VALUES (103, '部门管理', '1', '4', 'dept',             'system/dept/index',       1, 0, 'C', '0', '0', 'system:dept:list',        'tree',          'admin', NOW(), '', NULL, '部门管理菜单');
INSERT INTO sys_menu VALUES (104, '岗位管理', '1', '5', 'post',             'system/post/index',       1, 0, 'C', '0', '0', 'system:post:list',        'post',          'admin', NOW(), '', NULL, '岗位管理菜单');
INSERT INTO sys_menu VALUES (105, '字典管理', '1', '6', 'dict',             'system/dict/index',       1, 0, 'C', '0', '0', 'system:dict:list',        'dict',          'admin', NOW(), '', NULL, '字典管理菜单');
INSERT INTO sys_menu VALUES (106, '参数设置', '1', '7', 'config',           'system/config/index',     1, 0, 'C', '0', '0', 'system:config:list',      'edit',          'admin', NOW(), '', NULL, '参数设置菜单');
INSERT INTO sys_menu VALUES (107, '通知公告', '1', '8', 'notice',           'system/notice/index',     1, 0, 'C', '0', '0', 'system:notice:list',      'message',       'admin', NOW(), '', NULL, '通知公告菜单');
INSERT INTO sys_menu VALUES (108, '日志管理', '1', '9', 'log',              '',                        1, 0, 'M', '0', '0', '',                        'log',           'admin', NOW(), '', NULL, '日志管理菜单');
INSERT INTO sys_menu VALUES (109, '在线用户', '2', '1', 'online',           'monitor/online/index',    1, 0, 'C', '0', '0', 'monitor:online:list',     'online',        'admin', NOW(), '', NULL, '在线用户菜单');
INSERT INTO sys_menu VALUES (110, '定时任务', '2', '2', 'job',              'monitor/job/index',       1, 0, 'C', '0', '0', 'monitor:job:list',        'job',           'admin', NOW(), '', NULL, '定时任务菜单');
INSERT INTO sys_menu VALUES (111, '数据监控', '2', '3', 'druid',            'monitor/druid/index',     1, 0, 'C', '0', '0', 'monitor:druid:list',      'druid',         'admin', NOW(), '', NULL, '数据监控菜单');
INSERT INTO sys_menu VALUES (112, '服务监控', '2', '4', 'server',           'monitor/server/index',    1, 0, 'C', '0', '0', 'monitor:server:list',     'server',        'admin', NOW(), '', NULL, '服务监控菜单');
INSERT INTO sys_menu VALUES (113, '表单构建', '3', '1', 'build',            'tool/build/index',        1, 0, 'C', '0', '0', 'tool:build:list',         'build',         'admin', NOW(), '', NULL, '表单构建菜单');
INSERT INTO sys_menu VALUES (114, '代码生成', '3', '2', 'gen',              'tool/gen/index',          1, 0, 'C', '0', '0', 'tool:gen:list',           'code',          'admin', NOW(), '', NULL, '代码生成菜单');
INSERT INTO sys_menu VALUES (115, '系统接口', '3', '3', 'swagger',          'tool/swagger/index',      1, 0, 'C', '0', '0', 'tool:swagger:list',       'swagger',       'admin', NOW(), '', NULL, '系统接口菜单');

-- 初始化-字典类型表数据
INSERT INTO sys_dict_type VALUES (1, '用户性别', 'sys_user_sex',        '0', 'admin', NOW(), '', NULL, '用户性别列表');
INSERT INTO sys_dict_type VALUES (2, '菜单状态', 'sys_show_hide',       '0', 'admin', NOW(), '', NULL, '菜单状态列表');
INSERT INTO sys_dict_type VALUES (3, '系统开关', 'sys_normal_disable',  '0', 'admin', NOW(), '', NULL, '系统开关列表');
INSERT INTO sys_dict_type VALUES (4, '任务状态', 'sys_job_status',      '0', 'admin', NOW(), '', NULL, '任务状态列表');
INSERT INTO sys_dict_type VALUES (5, '任务分组', 'sys_job_group',       '0', 'admin', NOW(), '', NULL, '任务分组列表');
INSERT INTO sys_dict_type VALUES (6, '系统是否', 'sys_yes_no',          '0', 'admin', NOW(), '', NULL, '系统是否列表');
INSERT INTO sys_dict_type VALUES (7, '通知类型', 'sys_notice_type',     '0', 'admin', NOW(), '', NULL, '通知类型列表');
INSERT INTO sys_dict_type VALUES (8, '通知状态', 'sys_notice_status',   '0', 'admin', NOW(), '', NULL, '通知状态列表');
INSERT INTO sys_dict_type VALUES (9, '操作类型', 'sys_oper_type',       '0', 'admin', NOW(), '', NULL, '操作类型列表');
INSERT INTO sys_dict_type VALUES (10, '系统状态', 'sys_common_status',  '0', 'admin', NOW(), '', NULL, '登录状态列表');

-- 初始化-字典数据表数据
INSERT INTO sys_dict_data VALUES (1,  1,  '男',       '0',       'sys_user_sex',        '',   '',        'Y', '0', 'admin', NOW(), '', NULL, '性别男');
INSERT INTO sys_dict_data VALUES (2,  2,  '女',       '1',       'sys_user_sex',        '',   '',        'N', '0', 'admin', NOW(), '', NULL, '性别女');
INSERT INTO sys_dict_data VALUES (3,  3,  '未知',     '2',       'sys_user_sex',        '',   '',        'N', '0', 'admin', NOW(), '', NULL, '性别未知');
INSERT INTO sys_dict_data VALUES (4,  1,  '显示',     '0',       'sys_show_hide',       '',   'primary', 'Y', '0', 'admin', NOW(), '', NULL, '显示菜单');
INSERT INTO sys_dict_data VALUES (5,  2,  '隐藏',     '1',       'sys_show_hide',       '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '隐藏菜单');
INSERT INTO sys_dict_data VALUES (6,  1,  '正常',     '0',       'sys_normal_disable',  '',   'primary', 'Y', '0', 'admin', NOW(), '', NULL, '正常状态');
INSERT INTO sys_dict_data VALUES (7,  2,  '停用',     '1',       'sys_normal_disable',  '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '停用状态');
INSERT INTO sys_dict_data VALUES (8,  1,  '正常',     '0',       'sys_job_status',      '',   'primary', 'Y', '0', 'admin', NOW(), '', NULL, '正常状态');
INSERT INTO sys_dict_data VALUES (9,  2,  '暂停',     '1',       'sys_job_status',      '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '停用状态');
INSERT INTO sys_dict_data VALUES (10, 1,  '默认',     'DEFAULT', 'sys_job_group',       '',   '',        'Y', '0', 'admin', NOW(), '', NULL, '默认分组');
INSERT INTO sys_dict_data VALUES (11, 2,  '系统',     'SYSTEM',  'sys_job_group',       '',   '',        'N', '0', 'admin', NOW(), '', NULL, '系统分组');
INSERT INTO sys_dict_data VALUES (12, 1,  '是',       'Y',       'sys_yes_no',          '',   'primary', 'Y', '0', 'admin', NOW(), '', NULL, '系统默认是');
INSERT INTO sys_dict_data VALUES (13, 2,  '否',       'N',       'sys_yes_no',          '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '系统默认否');
INSERT INTO sys_dict_data VALUES (14, 1,  '通知',     '1',       'sys_notice_type',     '',   'warning', 'Y', '0', 'admin', NOW(), '', NULL, '通知');
INSERT INTO sys_dict_data VALUES (15, 2,  '公告',     '2',       'sys_notice_type',     '',   'success', 'N', '0', 'admin', NOW(), '', NULL, '公告');
INSERT INTO sys_dict_data VALUES (16, 1,  '正常',     '0',       'sys_notice_status',   '',   'primary', 'Y', '0', 'admin', NOW(), '', NULL, '正常状态');
INSERT INTO sys_dict_data VALUES (17, 2,  '关闭',     '1',       'sys_notice_status',   '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '关闭状态');
INSERT INTO sys_dict_data VALUES (18, 1,  '新增',     '1',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', NOW(), '', NULL, '新增操作');
INSERT INTO sys_dict_data VALUES (19, 2,  '修改',     '2',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', NOW(), '', NULL, '修改操作');
INSERT INTO sys_dict_data VALUES (20, 3,  '删除',     '3',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '删除操作');
INSERT INTO sys_dict_data VALUES (21, 4,  '授权',     '4',       'sys_oper_type',       '',   'primary', 'N', '0', 'admin', NOW(), '', NULL, '授权操作');
INSERT INTO sys_dict_data VALUES (22, 5,  '导出',     '5',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', NOW(), '', NULL, '导出操作');
INSERT INTO sys_dict_data VALUES (23, 6,  '导入',     '6',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', NOW(), '', NULL, '导入操作');
INSERT INTO sys_dict_data VALUES (24, 7,  '强退',     '7',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '强退操作');
INSERT INTO sys_dict_data VALUES (25, 8,  '生成代码', '8',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', NOW(), '', NULL, '生成操作');
INSERT INTO sys_dict_data VALUES (26, 9,  '清空数据', '9',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '清空操作');
INSERT INTO sys_dict_data VALUES (27, 1,  '成功',     '0',       'sys_common_status',   '',   'primary', 'N', '0', 'admin', NOW(), '', NULL, '正常状态');
INSERT INTO sys_dict_data VALUES (28, 2,  '失败',     '1',       'sys_common_status',   '',   'danger',  'N', '0', 'admin', NOW(), '', NULL, '停用状态');

-- 初始化-参数配置表数据
INSERT INTO sys_config VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName',     'skin-blue',     'Y', 'admin', NOW(), '', NULL, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow' );
INSERT INTO sys_config VALUES (2, '用户管理-账号初始密码',     'sys.user.initPassword',  '123456',        'Y', 'admin', NOW(), '', NULL, '初始化密码 123456' );
INSERT INTO sys_config VALUES (3, '主框架页-侧边栏主题',       'sys.index.sideTheme',    'theme-dark',    'Y', 'admin', NOW(), '', NULL, '深色主题theme-dark，浅色主题theme-light' );

-- 初始化-用户和角色关联表数据
INSERT INTO sys_user_role VALUES (1, 1);
INSERT INTO sys_user_role VALUES (2, 2);

-- 初始化-用户与岗位关联表数据
INSERT INTO sys_user_post VALUES (1, 1);
INSERT INTO sys_user_post VALUES (2, 2);

-- 初始化-角色和菜单关联表数据
INSERT INTO sys_role_menu VALUES (2, 1);
INSERT INTO sys_role_menu VALUES (2, 2);
INSERT INTO sys_role_menu VALUES (2, 3);
INSERT INTO sys_role_menu VALUES (2, 100);
INSERT INTO sys_role_menu VALUES (2, 101);
INSERT INTO sys_role_menu VALUES (2, 102);
INSERT INTO sys_role_menu VALUES (2, 103);
INSERT INTO sys_role_menu VALUES (2, 104);
INSERT INTO sys_role_menu VALUES (2, 105);
INSERT INTO sys_role_menu VALUES (2, 106);
INSERT INTO sys_role_menu VALUES (2, 107);
INSERT INTO sys_role_menu VALUES (2, 108);
INSERT INTO sys_role_menu VALUES (2, 109);
INSERT INTO sys_role_menu VALUES (2, 110);
INSERT INTO sys_role_menu VALUES (2, 111);
INSERT INTO sys_role_menu VALUES (2, 112);
INSERT INTO sys_role_menu VALUES (2, 113);
INSERT INTO sys_role_menu VALUES (2, 114);
INSERT INTO sys_role_menu VALUES (2, 115);

COMMIT;
-- === 业务表：卫星数据（BBOX 方案） ===
-- 若没有该表，请执行以下 DDL（建议单独执行以避免影响系统表初始化）

-- 真实可执行：创建聚合检索表与索引
CREATE TABLE IF NOT EXISTS dps_dataset (
  id                 BIGSERIAL PRIMARY KEY,
  job_id             VARCHAR(100),
  satellite          VARCHAR(20)      NOT NULL,
  payload            VARCHAR(20),
  level              VARCHAR(10)      NOT NULL,
  orbit_no           INTEGER,
  file_size_gb       NUMERIC(12,2),
  capture_start_time TIMESTAMPTZ,
  capture_end_time   TIMESTAMPTZ,
  receive_station    VARCHAR(50),
  min_lon            NUMERIC(9,6),
  min_lat            NUMERIC(9,6),
  max_lon            NUMERIC(9,6),
  max_lat            NUMERIC(9,6),
  browse_image_url   TEXT,
  thumb_image_url    TEXT,
  created_at         TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_dps_dataset_satellite ON dps_dataset(satellite);
CREATE INDEX IF NOT EXISTS idx_dps_dataset_level ON dps_dataset(level);
CREATE INDEX IF NOT EXISTS idx_dps_dataset_time ON dps_dataset(capture_start_time, capture_end_time);
CREATE INDEX IF NOT EXISTS idx_dps_dataset_job ON dps_dataset(job_id);
CREATE INDEX IF NOT EXISTS idx_dps_dataset_station ON dps_dataset(receive_station);
CREATE INDEX IF NOT EXISTS idx_dps_dataset_bbox ON dps_dataset(min_lon, min_lat, max_lon, max_lat);

-- 真实可执行：从现有归档表导入/汇聚到 dps_dataset（存在才执行）
DO $$
BEGIN
  -- GF01 L1a
  IF to_regclass('public.gf01_archive_l1a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF01',
      'L1a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf01_archive_l1a$$;
  END IF;

  -- GF01 L2a
  IF to_regclass('public.gf01_archive_l2a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF01',
      'L2a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf01_archive_l2a$$;
  END IF;

  -- GF02 L1a
  IF to_regclass('public.gf02_archive_l1a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF02',
      'L1a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf02_archive_l1a$$;
  END IF;

  -- GF02 L2a
  IF to_regclass('public.gf02_archive_l2a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF02',
      'L2a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf02_archive_l2a$$;
  END IF;

  -- GF03 L1a
  IF to_regclass('public.gf03_archive_l1a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF03',
      'L1a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf03_archive_l1a$$;
  END IF;

  -- GF03 L2 → 归一到 L2a（如需区分可后续细化）
  IF to_regclass('public.gf03_archive_l2') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF03',
      'L2a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf03_archive_l2$$;
  END IF;

  -- GF04 L1a
  IF to_regclass('public.gf04_archive_l1a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF04',
      'L1a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf04_archive_l1a$$;
  END IF;

  -- GF04 L2a
  IF to_regclass('public.gf04_archive_l2a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF04',
      'L2a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf04_archive_l2a$$;
  END IF;

  -- GF05 L1a
  IF to_regclass('public.gf05_archive_l1a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF05',
      'L1a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf05_archive_l1a$$;
  END IF;

  -- GF05 L2a
  IF to_regclass('public.gf05_archive_l2a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF05',
      'L2a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf05_archive_l2a$$;
  END IF;

  -- GF06 L1a
  IF to_regclass('public.gf06_archive_l1a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF06',
      'L1a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf06_archive_l1a$$;
  END IF;

  -- GF06 L2a
  IF to_regclass('public.gf06_archive_l2a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF06',
      'L2a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf06_archive_l2a$$;
  END IF;

  -- GF07 L1a
  IF to_regclass('public.gf07_archive_l1a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF07',
      'L1a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf07_archive_l1a$$;
  END IF;

  -- GF07 L2a
  IF to_regclass('public.gf07_archive_l2a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'GF07',
      'L2a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM gf07_archive_l2a$$;
  END IF;

  -- ZY3B L1a
  IF to_regclass('public.zy3b_archive_l1a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'ZY3B',
      'L1a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM zy3b_archive_l1a$$;
  END IF;

  -- ZY3B L2a
  IF to_regclass('public.zy3b_archive_l2a') IS NOT NULL THEN
    EXECUTE $$
    INSERT INTO dps_dataset
    (job_id, satellite, level, file_size_gb, capture_start_time, capture_end_time,
     min_lon, min_lat, max_lon, max_lat)
    SELECT
      TRIM(jobid),
      'ZY3B',
      'L2a',
      CASE WHEN filesize IS NULL THEN NULL ELSE ROUND(filesize/1024.0/1024.0/1024.0, 2) END,
      imagebegintime,
      imageendtime,
      LEAST(upperleftlong,  upperrightlong,  lowerleftlong,  lowerrightlong),
      LEAST(upperleftlat,   upperrightlat,   lowerleftlat,   lowerrightlat),
      GREATEST(upperleftlong, upperrightlong, lowerleftlong, lowerrightlong),
      GREATEST(upperleftlat,  upperrightlat,  lowerleftlat,  lowerrightlat)
    FROM zy3b_archive_l2a$$;
  END IF;
END$$;

-- 真实可执行：按卫星从 r0 表补充接收站与轨道号（存在才执行；orbitid 非数字将置空）
DO $$
BEGIN
  -- GF01
  IF to_regclass('public.gf01_archive_r0') IS NOT NULL THEN
    UPDATE dps_dataset d
    SET receive_station = r.station,
        orbit_no = NULLIF(regexp_replace(r.orbitid, '[^0-9]', '', 'g'), '')::INT
    FROM (
      SELECT TRIM(jobid) AS job_id, MIN(archivetime) AS mt,
             MIN(station) AS station, MIN(orbitid) AS orbitid
      FROM gf01_archive_r0 GROUP BY TRIM(jobid)
    ) r
    WHERE d.job_id = r.job_id AND d.satellite = 'GF01' AND d.receive_station IS NULL;
  END IF;

  -- GF02
  IF to_regclass('public.gf02_archive_r0') IS NOT NULL THEN
    UPDATE dps_dataset d
    SET receive_station = r.station,
        orbit_no = NULLIF(regexp_replace(r.orbitid, '[^0-9]', '', 'g'), '')::INT
    FROM (
      SELECT TRIM(jobid) AS job_id, MIN(archivetime) AS mt,
             MIN(station) AS station, MIN(orbitid) AS orbitid
      FROM gf02_archive_r0 GROUP BY TRIM(jobid)
    ) r
    WHERE d.job_id = r.job_id AND d.satellite = 'GF02' AND d.receive_station IS NULL;
  END IF;

  -- GF03
  IF to_regclass('public.gf03_archive_r0') IS NOT NULL THEN
    UPDATE dps_dataset d
    SET receive_station = r.station,
        orbit_no = NULLIF(regexp_replace(r.orbitid, '[^0-9]', '', 'g'), '')::INT
    FROM (
      SELECT TRIM(jobid) AS job_id, MIN(archivetime) AS mt,
             MIN(station) AS station, MIN(orbitid) AS orbitid
      FROM gf03_archive_r0 GROUP BY TRIM(jobid)
    ) r
    WHERE d.job_id = r.job_id AND d.satellite = 'GF03' AND d.receive_station IS NULL;
  END IF;

  -- GF04
  IF to_regclass('public.gf04_archive_r0') IS NOT NULL THEN
    UPDATE dps_dataset d
    SET receive_station = r.station,
        orbit_no = NULLIF(regexp_replace(r.orbitid, '[^0-9]', '', 'g'), '')::INT
    FROM (
      SELECT TRIM(jobid) AS job_id, MIN(archivetime) AS mt,
             MIN(station) AS station, MIN(orbitid) AS orbitid
      FROM gf04_archive_r0 GROUP BY TRIM(jobid)
    ) r
    WHERE d.job_id = r.job_id AND d.satellite = 'GF04' AND d.receive_station IS NULL;
  END IF;

  -- GF05
  IF to_regclass('public.gf05_archive_r0') IS NOT NULL THEN
    UPDATE dps_dataset d
    SET receive_station = r.station,
        orbit_no = NULLIF(regexp_replace(r.orbitid, '[^0-9]', '', 'g'), '')::INT
    FROM (
      SELECT TRIM(jobid) AS job_id, MIN(archivetime) AS mt,
             MIN(station) AS station, MIN(orbitid) AS orbitid
      FROM gf05_archive_r0 GROUP BY TRIM(jobid)
    ) r
    WHERE d.job_id = r.job_id AND d.satellite = 'GF05' AND d.receive_station IS NULL;
  END IF;

  -- GF06
  IF to_regclass('public.gf06_archive_r0') IS NOT NULL THEN
    UPDATE dps_dataset d
    SET receive_station = r.station,
        orbit_no = NULLIF(regexp_replace(r.orbitid, '[^0-9]', '', 'g'), '')::INT
    FROM (
      SELECT TRIM(jobid) AS job_id, MIN(archivetime) AS mt,
             MIN(station) AS station, MIN(orbitid) AS orbitid
      FROM gf06_archive_r0 GROUP BY TRIM(jobid)
    ) r
    WHERE d.job_id = r.job_id AND d.satellite = 'GF06' AND d.receive_station IS NULL;
  END IF;

  -- GF07
  IF to_regclass('public.gf07_archive_r0') IS NOT NULL THEN
    UPDATE dps_dataset d
    SET receive_station = r.station,
        orbit_no = NULLIF(regexp_replace(r.orbitid, '[^0-9]', '', 'g'), '')::INT
    FROM (
      SELECT TRIM(jobid) AS job_id, MIN(archivetime) AS mt,
             MIN(station) AS station, MIN(orbitid) AS orbitid
      FROM gf07_archive_r0 GROUP BY TRIM(jobid)
    ) r
    WHERE d.job_id = r.job_id AND d.satellite = 'GF07' AND d.receive_station IS NULL;
  END IF;

  -- ZY3B（若有 r0 表）
  IF to_regclass('public.zy3b_archive_r0') IS NOT NULL THEN
    UPDATE dps_dataset d
    SET receive_station = r.station,
        orbit_no = NULLIF(regexp_replace(r.orbitid, '[^0-9]', '', 'g'), '')::INT
    FROM (
      SELECT TRIM(jobid) AS job_id, MIN(archivetime) AS mt,
             MIN(station) AS station, MIN(orbitid) AS orbitid
      FROM zy3b_archive_r0 GROUP BY TRIM(jobid)
    ) r
    WHERE d.job_id = r.job_id AND d.satellite = 'ZY3B' AND d.receive_station IS NULL;
  END IF;
END$$;