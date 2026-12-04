/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名记录列表行（RegistrationRecordRowMapAssembler.toApiRow 24 键 + content 解析替换 + record_no 补零 +
 * 活动块 9 键 + status_name + tem_name，共 35 恒有键；**条件键 created_date/create_date（created null/0 缺失）与 tem_name**）。
 */
@Schema(name = "SelfserviceRegistrationRecordListRow")
public class SelfserviceRegistrationRecordListRowDoc {

	@Schema(description = "报名记录ID", example = "501")
	public Long record_id;

	@Schema(description = "报名活动ID", example = "101")
	public Long activity_id;

	@Schema(description = "会员用户ID", example = "2001")
	public Long user_id;

	@Schema(description = "会员手机号（**解密明文**；x-datapass-block 真值时脱敏 138******00；解密失败 → 空串）", example = "13800138000")
	public String mobile;

	@Schema(description = "小程序 appid", example = "wx1234567890abcdef")
	public String wxapp_appid;

	@Schema(description = "小程序 open_id", example = "oX-abc123")
	public String open_id;

	@Schema(description = "记录状态（pending/passed/rejected/verified/canceled）", example = "passed")
	public String status;

	@Schema(description = "报名表内容（**解析后的 JSON 数组**（卡片 formdata 元素 id/field_title/field_name/answer，其余键透传）；空/非数组/解析失败 → []；**列表不做 datapass 脱敏**（与详情不同））",
			example = "[{\"formdata\":[{\"id\":1,\"field_title\":\"姓名\",\"field_name\":\"username\",\"answer\":\"张三\"}]}]")
	public java.util.List<Object> content;

	@Schema(description = "审核拒绝原因（可被多语言覆盖：请求语言→zhCN 兜底，查询不带公司过滤）")
	public String reason;

	@Schema(description = "创建时间（Unix 秒，报名时间）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "公司ID（=JWT 公司）", example = "1")
	public Long company_id;

	@Schema(description = "核销时间（Unix 秒；未核销默认 0）", example = "0")
	public Long verify_time;

	@Schema(description = "核销操作员（默认空串）", example = "")
	public String verify_operator;

	@Schema(description = "真实姓名（**明文，不脱敏**）", example = "张三")
	public String true_name;

	@Schema(description = "表单填写手机号（**解密明文**；失败 → 空串；datapass 不脱敏本键）", example = "13800138000")
	public String form_mobile;

	@Schema(description = "分组编号", example = "G001")
	public String group_no;

	@Schema(description = "店铺ID（默认 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "报名编号（**字符串，至少 4 位左补零**）", example = "0501")
	public String record_no;

	@Schema(description = "表单模板ID", example = "1")
	public Long form_id;

	@Schema(description = "已获积分", example = "100")
	public Long get_points;

	@Schema(description = "核销码", example = "888666")
	public Long verify_code;

	@Schema(description = "是否白名单（Long 0/1）", example = "0")
	public Long is_white_list;

	@Schema(description = "备注（多语言覆盖规则同 reason）")
	public String remark;

	@Schema(description = "报名时间格式化（yyyy-MM-dd HH:mm:ss 固定 Asia/Shanghai；**条件键：created null/0 时本键与 create_date 均缺失**）", example = "2025-12-05 08:00:00")
	public String created_date;

	@Schema(description = "同 created_date（**历史重复键**，值相同；条件性相同）", example = "2025-12-05 08:00:00")
	public String create_date;

	@Schema(description = "活动名称（**当前公司查无此活动时回退为 activity_id 数值**（类型随之为数字）；存在时经多语言覆盖并 trim；活动缺失分支初值空串）",
			oneOf = {String.class, Long.class}, example = "新品试吃报名")
	public Object activity_name;

	@Schema(description = "活动开始时间（Unix 秒；活动缺失 → 0）", example = "1765000000")
	public Integer start_time;

	@Schema(description = "活动结束时间（Unix 秒；活动缺失 → 0）", example = "1765600000")
	public Integer end_time;

	@Schema(description = "报名人数上限（活动存在但 join_limit null → **1**；活动缺失 → 0）", example = "50")
	public Integer join_limit;

	@Schema(description = "是否短信通知（活动缺失 → null）", example = "true")
	public Boolean is_sms_notice;

	@Schema(description = "是否小程序通知（活动缺失 → null）", example = "false")
	public Boolean is_wxapp_notice;

	@Schema(description = "活动开始格式化（yyyy-MM-dd HH:mm:ss 固定 Asia/Shanghai；0/null/缺失 → 空串）", example = "2025-12-06 12:26:40")
	public String start_date;

	@Schema(description = "活动结束格式化（规则同 start_date）", example = "2025-12-13 10:13:20")
	public String end_date;

	@Schema(description = "活动扩展信息（存在时恒 9 键；活动缺失 → {}）")
	public SelfserviceRegistrationRecordListActivityInfoDoc activity_info;

	@Schema(description = "记录状态文案（待审核/已通过/已拒绝/已核销/已取消（Locale）；未知值原样；空 → 空串）", example = "已通过")
	public String status_name;

	@Schema(description = "模板名称（当前公司 form_template.tem_name 经多语言覆盖；**查无模板时回退为 form_id 数值**；**条件键：form_id null/≤0 或当前页无任何有效 form_id 时缺失**）",
			oneOf = {String.class, Long.class}, example = "通用报名表")
	public Object tem_name;
}
