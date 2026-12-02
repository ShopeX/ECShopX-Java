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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；添加优惠券请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DiscountCardController.createDiscountCard} → {@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）→
 * {@code DiscountCardCreateFacadeService.create}：先 {@code DiscountCardActionValidationService.validateCommon}
 * （card_type/title/color/description/quantity/begin_time/date_type 必填，least_cost/reduce_cost/discount 可选数值）
 * + {@code validateFixTermBeginTime}；card_type=new_gift → {@code validateNewGiftDateAndFields}
 * （date_type 必须 DATE_TYPE_LONG/DATE_TYPE_SHORT；lock_time/receive 必填）后**全量键**进入
 * {@code DiscountNewGiftCardCreateService.createKaquan}（kq_status 强制 10）；否则标准分支
 * {@code DiscountCardDoParamsService.apply} → {@code DiscountStandardCardCreateService.createKaquan}
 * （source_type/source_id 取 JWT operator_type/distributor_id）。两分支最终经
 * {@code DiscountCardsColumnApplier.apply} 写列。company_id 恒取 JWT（请求同名键被覆盖）；
 * authorizer_appid 取 JWT 但创建路径未使用。字段多为 PHP 风格柔性解析（{@code DiscountCardParamNormalize}）。
 * 与修改端点不同：创建校验失败全部为 ResourceException → 包装 422 **无 errors 键**（无 BadRequest 路径）。
 */
@Schema(
		name = "DiscountCardCreateBody",
		description =
				"添加优惠券入参（query/form 与 JSON body 合并，body 覆盖，Activated 选店最后写回；"
						+ "card_type/title/color/description/quantity/begin_time/date_type 必填；"
						+ "new_gift 分支另要求 date_type=DATE_TYPE_LONG/DATE_TYPE_SHORT 且 lock_time/receive 必填，全量键生效）")
public class DiscountCardCreateBodyDoc {

	@Schema(
			description =
					"卡券类型（必填非空，缺失 → 包装 422「请填写卡券类型」；分支选择器：new_gift → 新兑换券分支，其余 → 标准分支）。"
							+ "取值：cash 代金券 / discount 折扣券 / money 现金券 / gift 兑换券 / new_gift 兑换券(新)"
							+ "（证据：DiscountCardCreateFacadeService.create、DiscountCardDoParamsService.apply、DiscountCards.cardType 注释）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "cash")
	public String card_type;

	@Schema(description = "卡券名（必填非空，缺失 → 包装 422「请填写卡券标题」；写库并同步多语言切片）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "满减券")
	public String title;

	@Schema(description = "券颜色值（必填非空，缺失 → 包装 422「请填写卡券颜色」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "Color010")
	public String color;

	@Schema(description = "卡券使用说明（必填非空，缺失 → 包装 422「请填写卡券使用说明」；写库并同步多语言切片）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "满100减10，全场通用")
	public String description;

	@Schema(
			description = "发放数量（必填；解析后 1..2147483647，否则包装 422「填写的卡券数量范围超出范围」；>0 才写列）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
	public Object quantity;

	@Schema(
			description =
					"有效期开始时间（必填非空，缺失 → 包装 422「请填写卡券开始时间」；epoch 秒。标准分支 → begin_date；"
							+ "date_type=DATE_TYPE_FIX_TERM 时必须数值，否则「添加卡券出错,有效期数据填写有误,请仔细检查」；"
							+ "new_gift DATE_TYPE_LONG → begin_date（相对发放开始的天数偏移基准）；DATE_TYPE_SHORT → begin_date）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1780848000")
	public Object begin_time;

	@Schema(
			description =
					"有效期类型（必填非空，缺失 → 包装 422「请填写卡券日期类型」）。标准分支：DATE_TYPE_FIX_TERM → fixed_term=days、"
							+ "begin_date=begin_time、end_date=end_time(缺省\"\")；DATE_TYPE_FIX_TIME_RANGE → fixed_term=0、begin/end_date=begin/end_time；"
							+ "DATE_TYPE_FIX_MONTH → fixed_term=0、begin_date=begin_time、end_date=0；其他值原样写回。"
							+ "new_gift 分支：必须 DATE_TYPE_LONG（领取后 days 天有效）或 DATE_TYPE_SHORT（固定 begin/end_time 区间），"
							+ "否则包装 422「添加卡券出错, 活动类型错误」",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "DATE_TYPE_FIX_TIME_RANGE")
	public String date_type;

	@Schema(
			description = "有效期结束时间（epoch 秒；标准分支 → end_date，解析为 0 时置 0；new_gift DATE_TYPE_SHORT 必填数值；FIX_TIME_RANGE 且无 card_id 时 end<now → 包装 422「有效期结束时间必须大于今天」/「结束日期已过期，请重新确认」）",
			example = "1783526400")
	public Object end_time;

	@Schema(
			description = "有效天数（标准分支 DATE_TYPE_FIX_TERM → fixed_term；new_gift DATE_TYPE_LONG 必填数值 → fixed_term；随后从参数移除）",
			example = "30")
	public Object days;

	@Schema(
			description = "发放开始时间（epoch 秒；new_gift DATE_TYPE_LONG/DATE_TYPE_SHORT 必填数值，否则包装 422「添加卡券出错,有效期数据填写有误,请仔细检查」；整数柔性解析写列）",
			example = "1780848000")
	public Object send_begin_time;

	@Schema(description = "发放结束时间（epoch 秒；new_gift DATE_TYPE_SHORT 必填数值；整数柔性解析写列）", example = "1783526400")
	public Object send_end_time;

	@Schema(
			description =
					"兑换后锁定时间（小时；new_gift 必填数值，缺失 → 包装 422「添加卡券出错.」；大于券可用时长"
							+ "（DATE_TYPE_LONG → days×24 小时，DATE_TYPE_SHORT → (end_time-begin_time)/3600）→ 包装 422「锁定时间不能大于券使用时间」）",
			example = "72")
	public Object lock_time;

	@Schema(
			description = "是否前台直接领取（new_gift 必填非空，缺失 → 包装 422「添加卡券出错.」；true/\"true\"/\"1\" → 存 \"1\"，否则 \"0\"；new_gift 缺省时 applier 置 0）",
			example = "true")
	public Object receive;

	@Schema(description = "起用金额（元；可选但必须数值，否则包装 422「起用金额只能填写数字」；×100 四舍五入转分写列；cash/discount/money 门槛校验见 useCondition）", example = "100")
	public Object least_cost;

	@Schema(description = "减免金额（元；可选但必须数值，否则包装 422「减免金额只能填写数字」；×100 四舍五入转分写列）", example = "10")
	public Object reduce_cost;

	@Schema(description = "折扣数值（如 8.5 表示 8.5 折；可选但必须数值，否则包装 422「折扣只能填写数字」；存库值 = 100 - 折扣×10）", example = "8.5")
	public Object discount;

	@Schema(description = "最高消费限额（元；×100 四舍五入转分写列；discount 门槛校验见 useCondition）", example = "999999")
	public Object most_cost;

	@Schema(
			description =
					"使用门槛类型（仅标准分支读取用于金额交叉校验：==2 且 card_type=cash/money 时 least_cost≤reduce_cost → 包装 422"
							+ "「代金券减免金额必须小于最低消费金额」/「现金券减免金额必须小于最低消费金额」；card_type=discount 时校验 least_cost/most_cost 数值、"
							+ "least_cost≥0、least_cost<most_cost；不写库）",
			example = "2")
	public Object useCondition;

	@Schema(
			description = "核销场景（ONLINE 线上商城 / QUICK 快捷买单 / SWEEP 门店支付 / SELF 到店支付；标准分支 card_type≠gift 时强制置 ONLINE；SELF 且传 self_consume_code 时保留其整数值，否则置 0）",
			example = "ONLINE")
	public String use_scenes;

	@Schema(description = "自助核销验证码（仅 use_scenes=SELF 时取整数值写列，否则置 0）", example = "123456")
	public Object self_consume_code;

	@Schema(description = "适用平台（mall 商城 / store 门店；标准分支 card_type≠gift 时强制置 mall；use_all_shops=false 且 store 时 rel_shops_ids 必填）", example = "mall")
	public String use_platform;

	@Schema(
			description =
					"是否适用所有店铺（\"true\"（忽略大小写）→ 存 \"1\" 且 rel_shops_ids/distributor_id 置 \",\"；否则存 \"false\" 并按数组拼 CSV；"
							+ "new_gift 分支由 distributor_id 列表推导覆盖：非空 → false，空 → true）",
			example = "false")
	public String use_all_shops;

	@Schema(description = "适用门店 ID 数组（仅数组形态生效；use_all_shops=false 且 use_platform=store 时空 → 包装 422「适用门店必填」；拼 \",a,b,\" 写列）", example = "[1,2]")
	public List<Object> rel_shops_ids;

	@Schema(
			description =
					"适用店铺 ID 列表（标准分支仅数组形态读取 → 覆盖 distributor_id；use_all_shops=false 且 use_platform=mall 时键存在但为空 → 包装 422「适用店铺必填」；"
							+ "new_gift 分支接受数组或 JSON 串：非空 → distributor_id=整数列表、use_all_shops=false；空 → 全店铺 distributor_id=[]、use_all_shops=true）",
			example = "[1,2]")
	public Object distributor_ids;

	@Schema(
			description = "适用店铺 ID（数组/逗号分隔串/JSON 数组串均可；标准分支非空 → 覆盖 distributor_id 并置 use_all_shops=false；Activated 选店注入最后写回优先；new_gift 分支直接读取列表推导 use_all_shops）",
			example = "[1,2]")
	public Object distributor_id;

	@Schema(description = "关联店铺 ID 列表（标准分支 distributor_id 规范化为空时的回退来源；非空 → 覆盖 distributor_id 并置 use_all_shops=false）", example = "[3]")
	public Object rel_distributor_ids;

	@Schema(description = "门店自营标记（标准分支**区分大小写** \"true\" → 强制 use_all_shops=false、distributor_id=[\"0\"]；new_gift 分支不读取）", example = "false")
	public String store_self;

	@Schema(
			description =
					"使用时段类型数组（如 [\"MONDAY\",\"TUESDAY\"]；标准分支与 time_limit_date 笛卡尔组合生成 time_limit="
							+ "[{type,begin_hour,begin_minute,end_hour,end_minute}]；仅数组形态触发；生成后移除本键）",
			example = "[\"MONDAY\",\"TUESDAY\"]")
	public List<Object> time_limit_type;

	@Schema(description = "使用时段日期数组（元素 {begin_time:\"HH:mm\",end_time:\"HH:mm\"}；与 time_limit_type 组合；缺分钟按 0）", example = "[{\"begin_time\":\"09:00\",\"end_time\":\"18:00\"}]")
	public List<Object> time_limit_date;

	@Schema(
			description = "使用时段限制直写键（数组/对象/非空串；标准分支空数组/null 时补 7 天默认 [{type:MONDAY}…{type:SATURDAY}]；JSON 序列化存库）",
			example = "[{\"type\":\"MONDAY\",\"begin_hour\":9,\"begin_minute\":0,\"end_hour\":18,\"end_minute\":0}]")
	public Object time_limit;

	@Schema(description = "优惠券模板 ID-第三方（非空时按 company_id+card_code(+card_rule_code) 查重；冲突 → 包装 422「优惠券规则ID重复」；传 card_id 时排除该 ID）", example = "TPL001")
	public String card_code;

	@Schema(description = "优惠券规则 ID-第三方（标准分支缺省补 \"\"；参与 card_code 查重）", example = "RULE001")
	public String card_rule_code;

	@Schema(description = "每人限领数量（解析 ≤0 → 归一 1；>0 才写列）", example = "1")
	public Object get_limit;

	@Schema(description = "每人限核销数量（>0 才写列）", example = "1")
	public Object use_limit;

	@Schema(
			description =
					"商品适用范围选择器（标准分支：true → use_bound=0 全场；false/forbid → 按 rel_item_ids/use_bound 指定商品；"
							+ "category → use_bound=2 且 item_category 必填非空，否则包装 422「请选择主分类」；tag → use_bound=3 且 tag_ids 必填，否则「请选择标签」；"
							+ "brand → use_bound=4 且 brand_ids 必填，否则「请选择品牌」；new_gift 分支仅 forbid → false 归一，use_bound 由 items 推导）",
			example = "true")
	public String use_all_items;

	@Schema(description = "指定商品 ID 列表（数组或 JSON 数组串；标准分支 use_all_items=false 时解析写 rel_items；空列表移除本键；分类/标签/品牌模式下服务端置空）", example = "[6938]")
	public Object rel_item_ids;

	@Schema(
			description =
					"适用范围直写键（0 全场 / 1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌 / 5 指定商品除外；标准分支仅 rel_item_ids 存在且 use_all_items=false 时读取：5 保留，其余归一 1；"
							+ "其他模式下被 use_all_items 推导覆盖；new_gift 分支被 items 推导覆盖：非空 → 1，空 → 0）",
			example = "1")
	public Object use_bound;

	@Schema(description = "指定分类 ID 列表（数组或 JSON 数组串；use_all_items=category 时必填非空；写 rel_items(item_type=category) 并拼接分类名到 apply_scope）", example = "[10,20]")
	public Object item_category;

	@Schema(description = "商品标签 ID 列表（数组或 JSON 数组串；use_all_items=tag 时必填非空；存 \",a,b,\" CSV；写 rel_items(item_type=tag)）", example = "[\"5\",\"6\"]")
	public Object tag_ids;

	@Schema(description = "商品品牌 ID 列表（数组或 JSON 数组串；use_all_items=brand 时必填非空；存 \",a,b,\" CSV；写 rel_items(item_type=brand)）", example = "[\"7\"]")
	public Object brand_ids;

	@Schema(description = "rel_items 行商品类型（标准分支 rel_item_ids/use_all_items=true 路径使用；空白 → 默认 normal；new_gift 分支固定 normal）", example = "normal")
	public String item_type;

	@Schema(name = "abstract", description = "封面摘要（字符串或数组/对象——后者 JSON 序列化存库；PHP truthy 才写）", example = "全场满减")
	public Object abstract_;

	@Schema(description = "封面图片（字符串或数组/对象 JSON 序列化）", example = "[\"https://cdn.example.com/a.png\"]")
	public Object icon_url_list;

	@Schema(description = "图文列表（字符串或数组/对象 JSON 序列化）", example = "[{\"text\":\"说明\",\"url\":\"https://cdn.example.com/b.png\"}]")
	public Object text_image_list;

	@Schema(description = "兑换券兑换内容名称（字符串或数组/对象 JSON 序列化）", example = "兑换礼品")
	public Object gift;

	@Schema(description = "优惠券优惠详情（字符串或数组/对象 JSON 序列化）", example = "满100减10")
	public Object default_detail;

	@Schema(description = "团购券详情（非空串写列）", example = "团购详情")
	public String deal_detail;

	@Schema(description = "指定可用商品类目-代金券专用（非空串写列）", example = "食品")
	public String accept_category;

	@Schema(description = "指定不可用商品类目-代金券专用（非空串写列）", example = "烟酒")
	public String reject_category;

	@Schema(description = "购买 xx 可用类型门槛-仅兑换（非空串写列）", example = "购买指定商品可用")
	public String object_use_for;

	@Schema(description = "是否可与其他优惠共享（\"true\"（忽略大小写）→ 存 \"true\"，否则 \"false\"）", example = "false")
	public Object can_use_with_other_discount;

	@Schema(description = "客服电话（非空串写列）", example = "4000000000")
	public String service_phone;

	@Schema(description = "自定义外链入口名（非空串写列）", example = "更多优惠")
	public String custom_url_name;

	@Schema(description = "自定义跳转 URL（非空串写列）", example = "https://example.com/promo")
	public String custom_url;

	@Schema(description = "自定义入口右侧提示语（非空串写列）", example = "点击查看")
	public String custom_url_sub_title;

	@Schema(
			description = "卡券状态（标准分支整数柔性解析写列，缺省实体默认 0；new_gift 分支忽略请求值——强制 10 初始化，补全 items 与店铺范围后经修改端点升 0）",
			example = "0")
	public Object kq_status;

	@Schema(description = "指定会员等级 ID 列表（数组或 JSON 数组串 → \",a,b,\" CSV 写列）", example = "[1,2]")
	public Object grade_ids;

	@Schema(description = "指定付费会员等级 ID 列表（同 grade_ids）", example = "[3]")
	public Object vip_grade_ids;

	@Schema(
			description = "添加者类型（标准分支忽略请求值——恒取 JWT operator_type，缺省 admin；new_gift 分支请求值非空时写列）",
			example = "admin")
	public String source_type;

	@Schema(description = "添加者 ID（标准分支忽略请求值——恒取 JWT distributor_id，缺省 0；new_gift 分支请求值 long 柔性解析写列）", example = "0")
	public Object source_id;

	@Schema(description = "适用范围文案（标准分支服务端按分类/标签/品牌名重算覆盖、其余模式置空——请求值不生效；new_gift 分支请求值写列）", example = "")
	public String apply_scope;

	@Schema(description = "券类型（mall 商城券 / guide 导购专属券；非法/缺省归一 mall；两分支均写列）", example = "mall")
	public String coupon_type;

	@Schema(description = "导购发放数量（缺省 0；整数柔性解析；两分支均写列）", example = "0")
	public Object guide_issue_quantity;

	@Schema(description = "会员标签 ID 列表（new_gift 分支：数组或 JSON 数组串 → 写 rel_member_tags；标准分支不读取）", example = "[11,12]")
	public Object user_tag_ids;

	@Schema(
			description =
					"兑换商品列表（new_gift 分支：数组或 JSON 数组串，元素 {id:商品ID, limit:每人限兑数}；非空 → use_bound=1 并写 rel_items(item_type=normal,is_show=1,use_limit=limit)；"
							+ "空/缺省 → 占位 [{id:0}]、use_bound=0；标准分支不读取）",
			example = "[{\"id\":\"6938\",\"limit\":5785}]")
	public Object items;

	@Schema(description = "有效期开始时间直写键（date_type 非 FIX 换算类型时生效；FIX/LONG/SHORT 换算下被 begin_time 覆盖）", example = "1780848000")
	public Object begin_date;

	@Schema(description = "有效期结束时间直写键（date_type 非 FIX 换算类型时生效；空白串 → 0）", example = "1783526400")
	public Object end_date;

	@Schema(description = "有效天数直写键（date_type 非 FIX 换算类型时生效；>0 才写列）", example = "30")
	public Object fixed_term;

	@Schema(
			description =
					"卡券 ID（创建路径**仅影响校验、不写库**：标准分支传合法 ID 时豁免「结束时间早于当前」校验，并在 card_code 查重中排除该 ID；"
							+ "new_gift 分支不读取；自增主键由数据库生成）",
			example = "1")
	public Object card_id;
}