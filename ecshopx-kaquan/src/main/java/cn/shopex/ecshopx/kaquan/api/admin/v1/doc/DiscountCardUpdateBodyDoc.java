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
 * 仅 OpenAPI 文档；修改卡券请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DiscountCardController.updateDiscountCard} → {@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）→
 * {@code DiscountCardUpdateFacadeService.update}：card_type=="new_gift" 走新兑换券分支
 * （白名单 quantity/description/receive/grade_ids/vip_grade_ids/lock_time/kq_status/items/distributor_ids/user_tag_ids + card_id，
 * 其余键被丢弃；company_id 取 JWT），否则走标准分支（color/description/card_id 必填，
 * {@code DiscountCardDoParamsService.apply} → {@code DiscountStandardCardSetParamsService.apply} →
 * {@code DiscountStandardCardItemIdsService.apply} → {@code DiscountCardsColumnApplier.applyForUpdate}）。
 * company_id 恒取 JWT（请求同名键被覆盖）；authorizer_appid 取 JWT 但更新路径未使用。
 * 字段类型多为 PHP 风格柔性解析（{@code DiscountCardParamNormalize}）：数字可传数值或数字串。
 */
@Schema(
		name = "DiscountCardUpdateBody",
		description =
				"修改卡券入参（query/form 与 JSON body 合并，body 覆盖，Activated 选店最后写回；"
						+ "card_type=new_gift 时仅白名单键生效：quantity/description/receive/grade_ids/vip_grade_ids/"
						+ "lock_time/kq_status/items/distributor_ids/user_tag_ids + card_id）")
public class DiscountCardUpdateBodyDoc {

	@Schema(
			description =
					"卡券 ID（两分支均必填；数值或整数串；null/空白 → 包装 422「修改卡券出错. 没有指定 card_id」+ errors.card_id=[\"validation.required\"]；"
							+ "解析 ≤0 或 company_id+card_id 查无行 → 包装 422「该优惠券已失效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "433")
	public Object card_id;

	@Schema(
			description =
					"卡券类型（分支选择器：new_gift → 新兑换券分支，其余 → 标准分支；标准分支非空时写回该列）。"
							+ "取值：cash 代金券 / discount 折扣券 / money 现金券 / gift 兑换券 / new_gift 兑换券(新)"
							+ "（证据：DiscountCardUpdateFacadeService.update、DiscountCardDoParamsService.apply、DiscountCards.cardType 注释）",
			example = "cash")
	public String card_type;

	@Schema(
			description = "券颜色值（标准分支必填非空，缺失 → 包装 422「修改卡券出错.」+ errors.color=[\"validation.required\"]；new_gift 分支忽略；非空时写回）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "Color010")
	public String color;

	@Schema(
			description =
					"卡券使用说明（标准分支必填非空，缺失 → 包装 422 + errors.description=[\"validation.required\"]；new_gift 白名单键；"
							+ "非空时写回，并同步多语言表 title/description 切片）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "满100减10，全场通用")
	public String description;

	@Schema(description = "卡券名（标准分支非空时写回并同步多语言切片；new_gift 分支忽略——不在白名单）", example = "满减券")
	public String title;

	@Schema(
			description =
					"发放数量（标准分支必填且解析后非 0，否则包装 422「发放数量至少为1份」；new_gift 分支取绝对值，"
							+ "且不可小于剩余库存（原数量-已领取数），否则包装 422「减少数量不可少于目前剩余优惠券 N」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "100")
	public Object quantity;

	@Schema(
			description = "是否前台直接领取（true/\"true\"/\"1\" → 存 \"1\"，否则 \"0\"；两分支均生效）",
			example = "true")
	public Object receive;

	@Schema(
			description =
					"有效期类型（标准分支：DATE_TYPE_FIX_TERM → fixed_term=days、begin_date=begin_time、end_date=end_time(缺省\"\")；"
							+ "DATE_TYPE_FIX_TIME_RANGE → fixed_term=0、begin/end_date=begin/end_time，且不可缩小原区间"
							+ "（开始时间变大 →「修改卡券出错,有效期开始时间必须小于等于上次提交的开始时间」；结束时间变小 →「…结束时间必须大于等于上次提交的结束时间」）；"
							+ "DATE_TYPE_FIX_MONTH → fixed_term=0、begin_date=begin_time、end_date=0；其他值原样写回。new_gift 分支忽略）",
			example = "DATE_TYPE_FIX_TIME_RANGE")
	public String date_type;

	@Schema(description = "有效天数（标准分支 date_type=DATE_TYPE_FIX_TERM 时 → fixed_term；随后从参数移除；new_gift 分支忽略）", example = "30")
	public Object days;

	@Schema(
			description =
					"有效期开始时间（epoch 秒；标准分支 → begin_date；DATE_TYPE_FIX_TIME_RANGE 时 begin>end → 包装 422"
							+ "「有效期结束时间不可小于等于开始时间」；new_gift 分支忽略）",
			example = "1780848000")
	public Object begin_time;

	@Schema(
			description =
					"有效期结束时间（epoch 秒；标准分支 → end_date；解析为 0 时置 0；new_gift 分支忽略）",
			example = "1783526400")
	public Object end_time;

	@Schema(description = "有效期开始时间直写键（date_type 非三种 FIX 类型时生效；FIX 类型下被 begin_time 换算覆盖）", example = "1780848000")
	public Object begin_date;

	@Schema(description = "有效期结束时间直写键（date_type 非三种 FIX 类型时生效；空白串 → 0）", example = "1783526400")
	public Object end_date;

	@Schema(description = "有效天数直写键（date_type 非三种 FIX 类型时生效；FIX 类型下被换算覆盖）", example = "30")
	public Object fixed_term;

	@Schema(
			description =
					"使用门槛类型（仅读取用于金额交叉校验：==2 且 card_type=cash/money 时 least_cost≤reduce_cost → 包装 422"
							+ "「代金券减免金额必须小于最低消费金额」/「现金券减免金额必须小于最低消费金额」；card_type=discount 时校验 least_cost/most_cost 数值、"
							+ "least_cost≥0、least_cost<most_cost；不写库）",
			example = "2")
	public Object useCondition;

	@Schema(
			description = "起用金额（元；×100 四舍五入转分写回；cash/discount/money 门槛校验见 useCondition）",
			example = "100")
	public Object least_cost;

	@Schema(description = "减免金额（元；×100 四舍五入转分写回）", example = "10")
	public Object reduce_cost;

	@Schema(description = "最高消费限额（元；×100 四舍五入转分写回；discount 门槛校验见 useCondition）", example = "999999")
	public Object most_cost;

	@Schema(
			description = "折扣数值（如 8.5 表示 8.5 折；存库值 = 100 - 折扣×10，如 8.5 → 15；非空数字串才写回）",
			example = "8.5")
	public Object discount;

	@Schema(
			description =
					"核销场景（ONLINE 线上商城 / QUICK 快捷买单 / SWEEP 门店支付 / SELF 到店支付；card_type≠gift 时强制置 ONLINE；"
							+ "SELF 且传 self_consume_code 时保留其整数值，否则 self_consume_code 置 0）",
			example = "ONLINE")
	public String use_scenes;

	@Schema(description = "自助核销验证码（仅 use_scenes=SELF 时取整数值写回，否则置 0）", example = "123456")
	public Object self_consume_code;

	@Schema(
			description = "适用平台（mall 商城 / store 门店；card_type≠gift 时强制置 mall；use_all_shops=false 且 store 时 rel_shops_ids 必填）",
			example = "mall")
	public String use_platform;

	@Schema(
			description =
					"是否适用所有店铺（\"true\"（忽略大小写）→ 存 \"1\" 且 rel_shops_ids/distributor_id 置 \",\"；"
							+ "否则存 \"false\" 并按 rel_shops_ids/distributor_id 数组拼 CSV；store_self/distributor_id/rel_distributor_ids 可强制置 false）",
			example = "false")
	public String use_all_shops;

	@Schema(
			description = "适用门店 ID 数组（仅数组形态生效；use_all_shops=false 且 use_platform=store 时空 → 包装 422「适用门店必填」；拼 \",a,b,\" 写回）",
			example = "[1,2]")
	public List<Object> rel_shops_ids;

	@Schema(
			description =
					"适用店铺 ID 列表（标准分支仅数组形态读取 → 覆盖 distributor_id；use_all_shops=false 且 use_platform=mall 时键存在但为空 → 包装 422「适用店铺必填」；"
							+ "new_gift 分支接受数组或 JSON 串：非空 → distributor_id=整数列表、use_all_shops=false；空 → 全店铺 distributor_id=[]、use_all_shops=true）",
			example = "[1,2]")
	public Object distributor_ids;

	@Schema(
			description =
					"适用店铺 ID（数组/逗号分隔串/JSON 数组串均可；非空 → 覆盖 distributor_id 并置 use_all_shops=false；"
							+ "Activated 选店注入的 distributor_id 最后写回优先；new_gift 分支忽略——不在白名单）",
			example = "[1,2]")
	public Object distributor_id;

	@Schema(
			description = "关联店铺 ID 列表（distributor_id 规范化为空时的回退来源；非空 → 覆盖 distributor_id 并置 use_all_shops=false；new_gift 分支忽略）",
			example = "[3]")
	public Object rel_distributor_ids;

	@Schema(
			description = "门店自营标记（\"true\"（忽略大小写）→ 强制 use_all_shops=false、distributor_id=[\"0\"]；new_gift 分支忽略）",
			example = "false")
	public String store_self;

	@Schema(
			description =
					"使用时段类型数组（如 [\"MONDAY\",\"TUESDAY\"]；与 time_limit_date 笛卡尔组合生成 time_limit="
							+ "[{type,begin_hour,begin_minute,end_hour,end_minute}]；仅数组形态触发；生成后移除本键；new_gift 分支忽略）",
			example = "[\"MONDAY\",\"TUESDAY\"]")
	public List<Object> time_limit_type;

	@Schema(
			description =
					"使用时段日期数组（元素 {begin_time:\"HH:mm\",end_time:\"HH:mm\"}；与 time_limit_type 组合；缺分钟按 0；new_gift 分支忽略）",
			example = "[{\"begin_time\":\"09:00\",\"end_time\":\"18:00\"}]")
	public List<Object> time_limit_date;

	@Schema(
			description =
					"使用时段限制直写键（数组/对象/非空串；空数组/null 时标准分支补 7 天默认 [{type:MONDAY}…{type:SATURDAY}]；"
							+ "JSON 序列化存库；new_gift 分支忽略）",
			example = "[{\"type\":\"MONDAY\",\"begin_hour\":9,\"begin_minute\":0,\"end_hour\":18,\"end_minute\":0}]")
	public Object time_limit;

	@Schema(
			description =
					"优惠券模板 ID-第三方（非空时按 company_id+card_code(+card_rule_code) 查重，排除本卡券；冲突 → 包装 422「优惠券规则ID重复」）",
			example = "TPL001")
	public String card_code;

	@Schema(description = "优惠券规则 ID-第三方（缺省补 \"\"；参与 card_code 查重）", example = "RULE001")
	public String card_rule_code;

	@Schema(description = "每人限领数量（解析 ≤0 → 归一 1；>0 才写回；new_gift 分支忽略——不在白名单）", example = "1")
	public Object get_limit;

	@Schema(description = "每人限核销数量（>0 才写回；new_gift 分支忽略）", example = "1")
	public Object use_limit;

	@Schema(
			description =
					"商品适用范围选择器（true → use_bound=0 全场；false/forbid → 按 rel_item_ids/use_bound 指定商品；"
							+ "category → use_bound=2 且 item_category 必填非空，否则包装 422「请选择主分类」；tag → use_bound=3 且 tag_ids 必填，否则「请选择标签」；"
							+ "brand → use_bound=4 且 brand_ids 必填，否则「请选择品牌」；new_gift 分支忽略）",
			example = "true")
	public String use_all_items;

	@Schema(
			description =
					"指定商品 ID 列表（数组或 JSON 数组串；use_all_items=false 时解析写 rel_items；空列表移除本键；"
							+ "分类/标签/品牌模式下服务端置空；new_gift 分支忽略）",
			example = "[6938]")
	public Object rel_item_ids;

	@Schema(
			description =
					"适用范围直写键（0 全场 / 1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌 / 5 指定商品除外；"
							+ "仅 rel_item_ids 存在且 use_all_items=false 时读取：5 保留，其余归一 1；其他模式下被 use_all_items 推导覆盖；new_gift 分支忽略）",
			example = "1")
	public Object use_bound;

	@Schema(
			description = "指定分类 ID 列表（数组或 JSON 数组串；use_all_items=category 时必填非空；写 rel_items(item_type=category) 并拼接分类名到 apply_scope；new_gift 分支忽略）",
			example = "[10,20]")
	public Object item_category;

	@Schema(
			description =
					"商品标签 ID 列表（数组或 JSON 数组串；use_all_items=tag 时必填非空；存 \",a,b,\" CSV；写 rel_items(item_type=tag)；new_gift 分支忽略）",
			example = "[\"5\",\"6\"]")
	public Object tag_ids;

	@Schema(
			description = "商品品牌 ID 列表（数组或 JSON 数组串；use_all_items=brand 时必填非空；存 \",a,b,\" CSV；写 rel_items(item_type=brand)；new_gift 分支忽略）",
			example = "[\"7\"]")
	public Object brand_ids;

	@Schema(description = "rel_items 行商品类型（标准分支 rel_item_ids/use_all_items=true 路径使用；空白 → 默认 normal；new_gift 分支固定 normal）", example = "normal")
	public String item_type;

	@Schema(name = "abstract", description = "封面摘要（字符串或数组/对象——后者 JSON 序列化存库；PHP truthy 才写；new_gift 分支忽略）", example = "全场满减")
	public Object abstract_;

	@Schema(description = "封面图片（字符串或数组/对象 JSON 序列化；new_gift 分支忽略）", example = "[\"https://cdn.example.com/a.png\"]")
	public Object icon_url_list;

	@Schema(description = "图文列表（字符串或数组/对象 JSON 序列化；new_gift 分支忽略）", example = "[{\"text\":\"说明\",\"url\":\"https://cdn.example.com/b.png\"}]")
	public Object text_image_list;

	@Schema(description = "兑换券兑换内容名称（字符串或数组/对象 JSON 序列化；new_gift 分支忽略）", example = "兑换礼品")
	public Object gift;

	@Schema(description = "优惠券优惠详情（字符串或数组/对象 JSON 序列化；new_gift 分支忽略）", example = "满100减10")
	public Object default_detail;

	@Schema(description = "团购券详情（非空串写回；new_gift 分支忽略）", example = "团购详情")
	public String deal_detail;

	@Schema(description = "指定可用商品类目-代金券专用（非空串写回；new_gift 分支忽略）", example = "食品")
	public String accept_category;

	@Schema(description = "指定不可用商品类目-代金券专用（非空串写回；new_gift 分支忽略）", example = "烟酒")
	public String reject_category;

	@Schema(description = "购买 xx 可用类型门槛-仅兑换（非空串写回；new_gift 分支忽略）", example = "购买指定商品可用")
	public String object_use_for;

	@Schema(description = "是否可与其他优惠共享（\"true\"（忽略大小写）→ 存 \"true\"，否则 \"false\"；new_gift 分支忽略）", example = "false")
	public Object can_use_with_other_discount;

	@Schema(description = "客服电话（非空串写回；new_gift 分支忽略）", example = "4000000000")
	public String service_phone;

	@Schema(description = "自定义外链入口名（非空串写回；new_gift 分支忽略）", example = "更多优惠")
	public String custom_url_name;

	@Schema(description = "自定义跳转 URL（非空串写回；new_gift 分支忽略）", example = "https://example.com/promo")
	public String custom_url;

	@Schema(description = "自定义入口右侧提示语（非空串写回；new_gift 分支忽略）", example = "点击查看")
	public String custom_url_sub_title;

	@Schema(description = "发放开始时间（epoch 秒，整数柔性解析写回；new_gift 分支忽略）", example = "1780848000")
	public Object send_begin_time;

	@Schema(description = "发放结束时间（epoch 秒，整数柔性解析写回；new_gift 分支忽略）", example = "1783526400")
	public Object send_end_time;

	@Schema(
			description =
					"卡券状态（0 正常 / 2 关闭 / 10 初始化；new_gift：已关闭(2)不可改回其他状态 → 包装 422「暂停的卡券不允许重新启用」；"
							+ "INIT(10) 且同时具备 items 与店铺范围（distributor_id 键或 use_all_shops truthy）且传 kq_status=10 → 升为 0；标准分支整数柔性解析写回）",
			example = "0")
	public Object kq_status;

	@Schema(
			description =
					"兑换后锁定时间（小时；new_gift：大于券可用时长（DATE_TYPE_LONG → fixed_term×24 小时，否则 (end_date-begin_date)/3600）→ 包装 422"
							+ "「锁定时间不能大于券使用时间」；标准分支整数柔性解析写回）",
			example = "72")
	public Object lock_time;

	@Schema(
			description =
					"指定会员等级 ID 列表（数组或 JSON 数组串 → \",a,b,\" CSV 写回；new_gift：只可扩大领用范围——原全部会员时传非空列表、"
							+ "或新列表缺少原有 ID → 包装 422「指定会员只可扩大领用范围，不可缩小」）",
			example = "[1,2]")
	public Object grade_ids;

	@Schema(description = "指定付费会员等级 ID 列表（同 grade_ids；new_gift 同样只可扩大范围）", example = "[3]")
	public Object vip_grade_ids;

	@Schema(description = "添加者类型（如 distributor；非空串写回；new_gift 分支忽略）", example = "distributor")
	public String source_type;

	@Schema(description = "添加者 ID（如店铺 ID；long 柔性解析写回；new_gift 分支忽略）", example = "1")
	public Object source_id;

	@Schema(
			description = "适用范围文案（ColumnApplier 读取，但标准分支服务端按分类/标签/品牌名重算覆盖、其余模式置空——请求值不生效；new_gift 分支忽略）",
			example = "")
	public String apply_scope;

	@Schema(
			description = "券类型（mall 商城券 / guide 导购专属券；非法/缺省归一 mall；标准分支写回；new_gift 分支忽略请求值——恒写 mall）",
			example = "mall")
	public String coupon_type;

	@Schema(description = "导购发放数量（缺省 0；整数柔性解析；标准分支写回；new_gift 分支忽略请求值——恒写 0）", example = "0")
	public Object guide_issue_quantity;

	@Schema(
			description =
					"会员标签 ID 列表（仅 new_gift 白名单键；数组或 JSON 数组串；先清空 rel_member_tags 再按列表重建；标准分支忽略）",
			example = "[11,12]")
	public Object user_tag_ids;

	@Schema(
			description =
					"兑换商品列表（仅 new_gift 白名单键；数组或 JSON 数组串，元素 {id:商品ID, limit:每人限兑数}；"
							+ "非空 → use_bound=1 并重建 rel_items(item_type=normal,is_show=1,use_limit=limit)；空 → 占位 [{id:0}]、use_bound=0；"
							+ "卡券已生效（非 INIT 且已到开始时间）时本键与 distributor_id 被移除不生效；标准分支忽略）",
			example = "[{\"id\":\"6938\",\"limit\":5785}]")
	public Object items;
}