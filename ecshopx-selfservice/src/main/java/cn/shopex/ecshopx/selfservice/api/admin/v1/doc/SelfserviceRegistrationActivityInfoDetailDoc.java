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
 * 仅 OpenAPI 文档；报名活动详情（RegistrationActivityDataInfoService.toDetailMap 31 键 + 恒有派生键 area_name/enterprise_list/distributor_list，共 34 键）。
 * **member_level_list 为条件键**：仅 member_level 非空且非"0"时出现（示例含该键），故本 schema 不声明该字段。
 * 其元素形状：会员卡行 {grade_id:Long, grade_name:String}（grade_name 可被请求语言覆盖，命中覆盖时另可能带
 * description/background_pic_url/grade_background 字符串键）；VIP 行 {lv_type:String, grade_name:String}。
 * **会员卡/VIP 等级查询均不带公司过滤（实现如此）**。
 */
@Schema(name = "SelfserviceRegistrationActivityInfoDetail")
public class SelfserviceRegistrationActivityInfoDetailDoc {

	@Schema(description = "活动ID", example = "101")
	public Long activity_id;

	@Schema(description = "表单模板ID（未绑定为 0）", example = "1")
	public Long temp_id;

	@Schema(description = "活动名称（可被请求语言多语言表非空值覆盖，覆盖值不 trim）", example = "新品试吃报名")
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

	@Schema(description = "公司ID（=JWT 公司，跨租户视同不存在）", example = "1")
	public Long company_id;

	@Schema(description = "地区（落库原值：JSON 字符串/逗号分隔地址ID串/原样字符串；可被多语言覆盖；**area_name 按逗号拆分解析地址ID**，JSON 数组文本解析不出 ID → area_name 为空串）", example = "110000,110100")
	public String area;

	@Schema(description = "活动地点（可被多语言覆盖）", example = "科技园活动中心")
	public String place;

	@Schema(description = "详细地址（可被多语言覆盖）", example = "科苑路 15 号")
	public String address;

	@Schema(description = "活动简介（可被多语言覆盖）", example = "新品试吃线下活动")
	public String intro;

	@Schema(description = "报名表显示字段（JSON 字符串或原样字符串）", example = "[\"name\",\"mobile\"]")
	public String show_fields;

	@Schema(description = "活动图片（JSON 字符串或原样字符串；可被多语言覆盖）", example = "[\"https://cdn.example.com/reg/1.jpg\"]")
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

	@Schema(description = "企业ID列表（逗号分隔字符串）", example = "8,9")
	public String enterprise_ids;

	@Schema(description = "分组编号", example = "G001")
	public String group_no;

	@Schema(description = "会员等级（逗号分隔：数字 token 为会员卡 grade_id，非数字 token 为 vip_grade.lv_type）", example = "1,vip")
	public String member_level;

	@Schema(description = "店铺ID列表（逗号分隔字符串，创建时超 100 字符已截断）", example = "12,15")
	public String distributor_ids;

	@Schema(description = "报名提示语（可被多语言覆盖）", example = "每人限报一次")
	public String join_tips;

	@Schema(description = "提交表单提示语（可被多语言覆盖）", example = "提交后请等待审核")
	public String submit_form_tips;

	@Schema(description = "活动详情富文本（可被多语言覆盖）", example = "<p>活动详情</p>")
	public String content;

	@Schema(description = "店铺ID（创建时传入值，缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "地区名称（**恒有**；area 逗号拆分→数字 token 查 address.label **无分隔符拼接**；area 空/无数字 token → 空串）", example = "北京市市辖区")
	public String area_name;

	@Schema(description = "企业列表（**恒有**；enterprise_ids 空/\"0\"/无数字 token → []；元素 15 键）")
	public java.util.List<SelfserviceRegistrationActivityInfoEnterpriseRowDoc> enterprise_list;

	@Schema(description = "关联店铺列表（**恒有**；rel_shop 首行 distributor_id 为 null/0 或无关联 → []；元素 3 键）")
	public java.util.List<SelfserviceRegistrationActivityInfoDistributorRowDoc> distributor_list;
}
