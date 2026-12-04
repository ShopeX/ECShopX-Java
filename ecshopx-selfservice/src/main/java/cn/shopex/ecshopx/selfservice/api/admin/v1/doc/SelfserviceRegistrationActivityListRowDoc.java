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
 * 仅 OpenAPI 文档；报名活动列表行（RegistrationActivityDatalistService.activityToRow 31 实体键 + start_date/end_date +
 * status/status_name/distributor_name，共 36 恒有键；**total_join_num 为条件键**（当前页存在任一报名记录时才出现）。
 */
@Schema(name = "SelfserviceRegistrationActivityListRow")
public class SelfserviceRegistrationActivityListRowDoc {

	@Schema(description = "活动ID", example = "101")
	public Long activity_id;

	@Schema(description = "表单模板ID（未绑定为 0）", example = "1")
	public Long temp_id;

	@Schema(description = "活动名称（按请求语言多语言表非空值覆盖并 trim；读失败静默用原值；**LIKE 过滤按库内原值**，覆盖名不参与搜索）", example = "新品试吃报名")
	public String activity_name;

	@Schema(description = "开始时间（Unix 秒）", example = "1765000000")
	public Integer start_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765600000")
	public Integer end_time;

	@Schema(description = "报名人数上限", example = "50")
	public Integer join_limit;

	@Schema(description = "是否短信通知", example = "true")
	public Boolean is_sms_notice;

	@Schema(description = "是否小程序通知", example = "false")
	public Boolean is_wxapp_notice;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "公司ID（=JWT 公司）", example = "1")
	public Long company_id;

	@Schema(description = "地区（落库原值：JSON 字符串或原样字符串；未传为 null）", example = "[\"广东省\",\"深圳市\",\"南山区\"]")
	public String area;

	@Schema(description = "活动地点（未传为 null）", example = "科技园活动中心")
	public String place;

	@Schema(description = "详细地址（未传为 null）", example = "科苑路 15 号")
	public String address;

	@Schema(description = "活动简介（未传为 null）", example = "新品试吃线下活动")
	public String intro;

	@Schema(description = "报名表显示字段（JSON 字符串或原样字符串）", example = "[\"name\",\"mobile\"]")
	public String show_fields;

	@Schema(description = "活动图片（JSON 字符串或原样字符串）", example = "[\"https://cdn.example.com/reg/1.jpg\"]")
	public String pics;

	@Schema(description = "报名赠送积分", example = "100")
	public Integer gift_points;

	@Schema(description = "是否允许重复报名（0/1）", example = "0")
	public Integer is_allow_duplicate;

	@Schema(description = "是否允许取消报名（0/1）", example = "1")
	public Integer is_allow_cancel;

	@Schema(description = "是否线下核销（0/1）", example = "1")
	public Integer is_offline_verify;

	@Schema(description = "报名是否需审核（0/1）", example = "0")
	public Integer is_need_check;

	@Schema(description = "是否启用白名单（0/1）", example = "0")
	public Integer is_white_list;

	@Schema(description = "企业ID列表（逗号分隔字符串；未传为空串）", example = "8,9")
	public String enterprise_ids;

	@Schema(description = "分组编号（未传为空串）", example = "G001")
	public String group_no;

	@Schema(description = "会员等级（逗号分隔字符串；未传为 null）", example = "1,2")
	public String member_level;

	@Schema(description = "店铺ID列表（逗号分隔字符串，创建时超 100 字符已截断）", example = "12,15")
	public String distributor_ids;

	@Schema(description = "报名提示语（未传为 null）", example = "每人限报一次")
	public String join_tips;

	@Schema(description = "提交表单提示语（未传为 null）", example = "提交后请等待审核")
	public String submit_form_tips;

	@Schema(description = "活动详情富文本（未传为 null）", example = "<p>活动详情</p>")
	public String content;

	@Schema(description = "店铺ID（创建时传入值，缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "开始时间格式化（yyyy-MM-dd HH:mm:ss，**服务器默认时区**；start_time null/0 → null）", example = "2025-12-06 12:26:40")
	public String start_date;

	@Schema(description = "结束时间格式化（规则同 start_date）", example = "2025-12-13 10:13:20")
	public String end_date;

	@Schema(description = "状态码（start_time>now → waiting；end_time<now → end；否则 ongoing）", example = "ongoing")
	public String status;

	@Schema(description = "状态文案（按请求 Locale 取消息：待开始/已结束/进行中，zh_CN 值）", example = "进行中")
	public String status_name;

	@Schema(description = "关联店铺名称数组（rel_shop distributor_id>0 去重后查**当前公司** distributor.name；**即使按 distributor_id 过滤也列出全部关联店铺**；无关联为 []）", example = "[\"城东门店\",\"城西门店\"]")
	public java.util.List<String> distributor_name;

	@Schema(description = "报名记录数（**COUNT(user_id) 记录行数，非去重人数**，限当前公司；**条件键：当前页所有活动均无报名记录时整键缺失**；有任一行命中时其余行补 0；超 Integer.MAX_VALUE 钳位）", example = "3")
	public Integer total_join_num;
}
