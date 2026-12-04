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
 * 仅 OpenAPI 文档；新增报名活动成功 data（RegistrationActivityCreateService.buildResponseMap，**恒 31 键**，
 * 值为 INSERT 后实体字段；未提供的可选字段为 null 或实体默认值（enterprise_ids/group_no/distributor_ids 空串、join_limit 0））。
 */
@Schema(name = "SelfserviceRegistrationActivityCreateRow")
public class SelfserviceRegistrationActivityCreateRowDoc {

	@Schema(description = "活动ID（INSERT 回填；null/≤0 → 422「创建报名活动失败」）", example = "101")
	public Long activity_id;

	@Schema(description = "表单模板ID（缺省 0）", example = "1")
	public Long temp_id;

	@Schema(description = "活动名称（请求值 trim 后落库）", example = "新品试吃报名")
	public String activity_name;

	@Schema(description = "开始时间（Unix 秒）", example = "1765000000")
	public Integer start_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765600000")
	public Integer end_time;

	@Schema(description = "报名人数上限（未传时实体默认 0）", example = "50")
	public Integer join_limit;

	@Schema(description = "是否短信通知（布尔；真值判定 true/1，其余 false）", example = "true")
	public Boolean is_sms_notice;

	@Schema(description = "是否小程序通知（布尔；真值判定同 is_sms_notice）", example = "false")
	public Boolean is_wxapp_notice;

	@Schema(description = "创建时间（Unix 秒，服务器当前时间）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，=created）", example = "1764892800")
	public Integer updated;

	@Schema(description = "公司ID（Operator JWT company_id）", example = "1")
	public Long company_id;

	@Schema(description = "地区（JSON 字符串或原样字符串；未传为 null）", example = "[\"广东省\",\"深圳市\",\"南山区\"]")
	public String area;

	@Schema(description = "活动地点（未传为 null）", example = "科技园活动中心")
	public String place;

	@Schema(description = "详细地址（未传为 null）", example = "科苑路 15 号")
	public String address;

	@Schema(description = "活动简介（未传为 null）", example = "新品试吃线下活动")
	public String intro;

	@Schema(description = "报名表显示字段（JSON 字符串或原样字符串；未传为 null）", example = "[\"name\",\"mobile\"]")
	public String show_fields;

	@Schema(description = "活动图片（JSON 字符串或原样字符串；未传为 null）", example = "[\"https://cdn.example.com/reg/1.jpg\"]")
	public String pics;

	@Schema(description = "报名赠送积分（缺省 0）", example = "100")
	public Integer gift_points;

	@Schema(description = "是否允许重复报名（0/1；缺省 0）", example = "0")
	public Integer is_allow_duplicate;

	@Schema(description = "是否允许取消报名（0/1；缺省 0）", example = "1")
	public Integer is_allow_cancel;

	@Schema(description = "是否线下核销（0/1；缺省 0）", example = "1")
	public Integer is_offline_verify;

	@Schema(description = "报名是否需审核（0/1；缺省 0）", example = "0")
	public Integer is_need_check;

	@Schema(description = "是否启用白名单（0/1；缺省 0）", example = "0")
	public Integer is_white_list;

	@Schema(description = "企业ID列表（逗号分隔字符串；未传为实体默认空串）", example = "8,9")
	public String enterprise_ids;

	@Schema(description = "分组编号（未传为实体默认空串）", example = "G001")
	public String group_no;

	@Schema(description = "会员等级（逗号分隔字符串；未传为 null）", example = "1,2")
	public String member_level;

	@Schema(description = "店铺ID列表（逗号分隔字符串，**超 100 字符已截断**；未传且 distributor_id≤0 时为实体默认空串）", example = "12,15")
	public String distributor_ids;

	@Schema(description = "报名提示语（未传为 null）", example = "每人限报一次")
	public String join_tips;

	@Schema(description = "提交表单提示语（未传为 null）", example = "提交后请等待审核")
	public String submit_form_tips;

	@Schema(description = "活动详情富文本（未传为 null）", example = "<p>活动详情</p>")
	public String content;

	@Schema(description = "店铺ID（请求 distributor_id，缺省 0）", example = "0")
	public Long distributor_id;
}
