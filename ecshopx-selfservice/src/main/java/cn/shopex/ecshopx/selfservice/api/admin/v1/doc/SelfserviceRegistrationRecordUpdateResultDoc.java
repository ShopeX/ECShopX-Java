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
 * 仅 OpenAPI 文档；更新报名记录 result（RegistrationRecordRowMapAssembler.toApiRow，**恒 24 键**；
 * content 为原始字符串、record_no 为原始数值——与列表/详情端点的加工形态不同）。
 */
@Schema(name = "SelfserviceRegistrationRecordUpdateResult")
public class SelfserviceRegistrationRecordUpdateResultDoc {

	@Schema(description = "报名记录ID", example = "501")
	public Long record_id;

	@Schema(description = "报名活动ID", example = "101")
	public Long activity_id;

	@Schema(description = "会员用户ID", example = "2001")
	public Long user_id;

	@Schema(description = "会员手机号（**解密明文**；失败 → 空串）", example = "13800138000")
	public String mobile;

	@Schema(description = "小程序 appid", example = "wx1234567890abcdef")
	public String wxapp_appid;

	@Schema(description = "小程序 open_id", example = "oX-abc123")
	public String open_id;

	@Schema(description = "记录状态（pending/passed/rejected/verified/canceled）", example = "passed")
	public String status;

	@Schema(description = "报名表内容（**原始 JSON 字符串**（与列表的解析数组不同）；未设置为 null）", example = "[{\"formdata\":[{\"id\":1,\"field_title\":\"姓名\",\"field_name\":\"username\",\"answer\":\"张三\"}]}]")
	public String content;

	@Schema(description = "审核拒绝原因")
	public String reason;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，本次更新已置 now）", example = "1764979200")
	public Integer updated;

	@Schema(description = "公司ID（=JWT 公司）", example = "1")
	public Long company_id;

	@Schema(description = "核销时间（Unix 秒；未核销 0）", example = "0")
	public Long verify_time;

	@Schema(description = "核销操作员", example = "")
	public String verify_operator;

	@Schema(description = "真实姓名（明文）", example = "张三")
	public String true_name;

	@Schema(description = "表单填写手机号（解密明文；失败 → 空串）", example = "13800138000")
	public String form_mobile;

	@Schema(description = "分组编号", example = "G001")
	public String group_no;

	@Schema(description = "店铺ID", example = "0")
	public Long distributor_id;

	@Schema(description = "报名编号（**原始数值**（本响应不做 4 位补零，与列表/详情不同））", example = "501")
	public Long record_no;

	@Schema(description = "表单模板ID", example = "1")
	public Long form_id;

	@Schema(description = "已获积分", example = "100")
	public Long get_points;

	@Schema(description = "核销码", example = "888666")
	public Long verify_code;

	@Schema(description = "是否白名单（Long 0/1）", example = "0")
	public Long is_white_list;

	@Schema(description = "备注（本次提供时为新值，否则原值）", example = "电话确认参加")
	public String remark;
}
