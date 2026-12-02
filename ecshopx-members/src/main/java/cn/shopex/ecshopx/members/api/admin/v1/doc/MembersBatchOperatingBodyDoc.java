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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量操作会员请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ExportDataController.batchProcessMemberData}（:112-143）merged(query+body，body 覆盖)；
 * {@code AdminMemberBatchOperatingService.batchProcessMemberData}（:97-209）+ {@code parseUserIdSelection}（:254-315）+
 * {@code AdminMemberBatchOperatingFilterService.buildFilter}（:49-139）。
 * 选择：user_id 缺失/空白/空 → 数据过滤模式（buildFilter）；提供（标量/数组）→ ID 列表（非整数 → 422「会员ID必须为整数」）。
 * action_type：rel_tag（tag_ids）/ give_coupon（couponsids + 可选 tag_ids 交集）/ send_sms（sms_content）/
 * vip_delay（vip_grade_form{vip_grade_id,add_day>0}；filter=expired 走过期延期分支）/ set_grade（grade_form{grade_id,remarks}）。
 * 数据过滤键（数据过滤模式）：mobile/username 加密等值、remarks 模糊、name 等值、inviter_id/user_card_code、
 * time_start_begin/end（创建范围）、birthday_start/end、have_consume、point 系（eq/gte/lte 多别名）、grade_id/vip_grade（notvip 排除）、
 * shop_id/distributor_id（柔性 ID 列表）、tag_id。
 * company_id 由 JWT 注入（非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersBatchOperatingBody",
		description = "批量操作会员请求体（user_id 选择或数据过滤；action_type 决定动作参数）")
public class MembersBatchOperatingBodyDoc {

	@Schema(description = "会员 ID 选择（可选；标量或数组；缺失/空白/空 → 数据过滤模式；null/空白元素 → 422「会员ID必填」；非整数 → 422「会员ID必须为整数」）",
			example = "[1,2,3]")
	public Object user_id;

	@Schema(description = "动作类型（rel_tag 关联标签 / give_coupon 发券 / send_sms 群发短信 / vip_delay 付费会员延期 / set_grade 设置等级）",
			example = "rel_tag")
	public String action_type;

	@Schema(description = "标签 ID 列表（rel_tag 动作；give_coupon 时可选，与选择交集，交集空 → msg「根据标签未找到符合条件的会员」）",
			example = "[1,2]")
	public Object tag_ids;

	@Schema(description = "优惠券 ID 列表（give_coupon 动作；库存已发完校验）", example = "[10,11]")
	public Object couponsids;

	@Schema(description = "短信内容（send_sms 动作）", example = "尊敬的会员您好")
	public String sms_content;

	@Schema(description = "付费会员延期表单（vip_delay 动作；JSON 对象字符串 {vip_grade_id, add_day}；格式错 → 422「vip_grade_form 格式错误」；add_day≤0 → 422「请填写正确的延期天数」；等级无效 → 422「无效的付费会员等级」）",
			example = "{\"vip_grade_id\":1,\"add_day\":30}")
	public Object vip_grade_form;

	@Schema(description = "等级设置表单（set_grade 动作；JSON 对象字符串 {grade_id, remarks}；格式错 → 422「grade_form 格式错误」）",
			example = "{\"grade_id\":2,\"remarks\":\"升级\"}")
	public Object grade_form;

	@Schema(description = "过滤标记（vip_delay 动作 filter=expired → 过期会员延期分支，直接返回「已经处理成功」）", example = "expired")
	public String filter;

	@Schema(description = "手机号过滤（数据过滤模式；加密等值匹配）", example = "13800138000")
	public String mobile;

	@Schema(description = "备注过滤（数据过滤模式；模糊匹配）", example = "VIP")
	public String remarks;

	@Schema(description = "邀请人 ID 过滤（数据过滤模式；long）", example = "0")
	public Long inviter_id;

	@Schema(description = "用户卡号过滤（数据过滤模式；等值）", example = "")
	public String user_card_code;

	@Schema(description = "用户名过滤（数据过滤模式；加密等值匹配）", example = "张三")
	public String username;

	@Schema(description = "昵称过滤（数据过滤模式；等值）", example = "张三")
	public String name;

	@Schema(description = "创建时间起（数据过滤模式；日期表达式解析为 Unix 秒；与 time_start_end 成对）", example = "2026-01-01")
	public String time_start_begin;

	@Schema(description = "创建时间止（数据过滤模式；日期表达式）", example = "2026-12-31")
	public String time_start_end;

	@Schema(description = "生日起（数据过滤模式；日期表达式 → ISO 日期）", example = "1990-01-01")
	public String birthday_start;

	@Schema(description = "生日止（数据过滤模式；日期表达式 → ISO 日期）", example = "1990-12-31")
	public String birthday_end;

	@Schema(description = "是否有消费过滤（数据过滤模式；true/false）", example = "true")
	public String have_consume;

	@Schema(description = "积分等值过滤（数据过滤模式；别名 point_eq/pointEq）", example = "100")
	public Long point;

	@Schema(description = "积分下限过滤（数据过滤模式；别名 point|gte/pointGte/point_start）", example = "0")
	public Long point_gte;

	@Schema(description = "积分上限过滤（数据过滤模式；别名 point|lte/pointLte/point_end）", example = "1000")
	public Long point_lte;

	@Schema(description = "会员卡等级过滤（数据过滤模式；纯数字 → 等级等值且排除付费 VIP；非数字 → 付费等级表达式）", example = "1")
	public String grade_id;

	@Schema(description = "付费会员等级表达式（数据过滤模式；覆盖 grade_id 表达式；notvip → 排除付费 VIP 会员）", example = "notvip")
	public String vip_grade;

	@Schema(description = "门店 ID 列表（数据过滤模式；柔性解析：标量/逗号串/数组，0/非法忽略）", example = "[1,2]")
	public Object shop_id;

	@Schema(description = "分销商 ID 列表（数据过滤模式；柔性解析）", example = "[1,2]")
	public Object distributor_id;

	@Schema(description = "标签 ID 过滤（数据过滤模式；tag_id 键，柔性 ID 列表）", example = "[1,2]")
	public Object tag_id;
}