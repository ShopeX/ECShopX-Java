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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；修改秒杀请求体（PUT /seckillactivity/update，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 SeckillActivityCreateService.updateSeckillActivity（@Transactional）：校验同创建 + seckill_id 必填 +
 * **normal 类型仅 waiting（未进入发布/售卖且未禁用）可编辑**（否则 422「当前活动不可编辑」；limited_time_sale 无状态限制）；
 * guard 排除自身；rel_goods 全删重建。
 */
@Schema(name = "PromotionsSeckillUpdateBody")
public class PromotionsSeckillUpdateBodyDoc {

	@Schema(description = "秒杀活动 ID（**必填正整数**；缺失/非数字/≤0 → 422「秒杀活动 ID 必填」；id+company 查无/UPDATE 0 行/重查消失 → 422「未查询到更新数据」）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object seckill_id;

	@Schema(description = "活动名称（**必填非空**；否则 422「活动名称必填」；写多语言表）",
			example = "双12秒杀", requiredMode = Schema.RequiredMode.REQUIRED)
	public String activity_name;

	@Schema(description = "活动开始时间（**必填**；epoch 秒/毫秒（≥1e12 ÷1000）、yyyy-MM-dd（系统时区）、yyyy-MM-dd HH:mm:ss（**固定 Asia/Shanghai**）；"
			+ "缺失 → 422「活动时间必填」；bool/对象/数组/非法 → 422「活动时间格式不正确」（复用 groups 文案）；**start≥end → 422「开始时间须早于结束时间」**）",
			example = "2026-12-10 10:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object activity_start_time;

	@Schema(description = "活动结束时间（**必填**，格式同 start）",
			example = "2026-12-10 12:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object activity_end_time;

	@Schema(description = "活动发布/预热时间（**必填**，格式同 start；**release>start → 422「发布时间不能晚于开始时间」**）",
			example = "2026-12-10 09:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object activity_release_time;

	@Schema(description = "有效期（分钟，**必填数字且 >1**（字符串数字拒绝）；否则 422「有效期须大于1分钟」）",
			example = "30", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer validity_period;

	@Schema(description = "商品行数组（**必填非空**（数组或 JSON 数组字符串；非法 → 422「商品列表格式错误」；空 → 422「请绑定商品」）；"
			+ "含赠品 SKU → 422「存在赠品SKU，不可参加秒杀活动」；item_id 去重保序）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<PromotionsSeckillUpdateItemDoc> items;

	@Schema(description = "秒杀类型（可选；空白回退 normal；normal 秒杀 / limited_time_sale 限时特惠；**normal 行 activity_store 须 >0**；特惠支持人群标签）",
			example = "normal", allowableValues = {"normal", "limited_time_sale"})
	public String seckill_type;

	@Schema(description = "店铺 ID（可选；数组→CSV/字符串 CSV；归一链 body→query→Activated 属性→JWT；落库 \",csv,\" 包装；guard shop_ids 取正整数）",
			example = "5,6")
	public Object distributor_id;

	@Schema(description = "活动总限额（元，可选；null/false/空白 → 0；**字符串长度 >13 → 422「金额位数不能超过13位」**；非 0 ×100 DOWN 存分；非法数字静默 0）",
			example = "0")
	public Object limit_total_money;

	@Schema(description = "单人限额（元，可选；校验/转换同 limit_total_money）", example = "0")
	public Object limit_money;

	@Schema(description = "是否活动返佣（可选 bool 宽松解析，缺省 false）", example = "false")
	public Object is_activity_rebate;

	@Schema(description = "是否包邮（可选 bool 宽松解析，缺省 false）", example = "true")
	public Object is_free_shipping;

	@Schema(description = "活动图 URL（可选；空白 → null；写多语言表）", example = "https://cdn.example.com/seckill.jpg")
	public String ad_pic;

	@Schema(description = "活动描述（可选；空白 → null）", example = "限时秒杀")
	public String description;

	@Schema(description = "扩展 JSON（可选；空白 → null，原样字符串落库）", example = "")
	public String otherext;

	@Schema(description = "商品类型（可选；空白 → normal）", example = "normal")
	public String item_type;

	@Schema(description = "适用范围（可选；goods/数字字符串/数字 → 对应整数；其他/缺省 → 1）", example = "1")
	public Object use_bound;

	@Schema(description = "人群标签 ID 列表（**仅 limited_time_sale 生效**；数组/JSON 数组字符串；非正元素忽略；非法 → 422「member_tag_ids 格式错误」；"
			+ "非空时校验标签本公司存在且平台标签（distributor_id=0）或系统标签，否则 422「标签不存在或不可用」；空 → 落 \"[]\"）",
			example = "[1,2]")
	public Object member_tag_ids;

	@Schema(description = "人群模式（仅 limited_time_sale 且标签非空时生效；空白 → include；原样落库）", example = "include")
	public String member_tag_mode;

	@Schema(description = "多语言语言标签（可选；country_code 非空优先；决定 activity_name/ad_pic 多语言写读表后缀）", example = "zh-CN")
	public String country_code;

	@Schema(name = "PromotionsSeckillUpdateItem", description = "秒杀商品行")
	public static class PromotionsSeckillUpdateItemDoc {

		@Schema(description = "SKU 商品 ID（**必填正整数**；缺失/非法 → 422「商品id参数缺失」；目录查无的行落库时跳过）",
				example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object item_id;

		@Schema(description = "商品标题（**必填非空**；否则 422「商品标题参数缺失」；落库空时回退目录 item_name）",
				example = "口罩", requiredMode = Schema.RequiredMode.REQUIRED)
		public String item_title;

		@Schema(description = "秒杀价（元，**必填 >0**；缺失 → 422「商品活动价格参数缺失」；≤0/非法 → 422「商品「{标题}」秒杀价格须大于0」；×100 DOWN 存分）",
				example = "9.90", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object activity_price;

		@Schema(description = "秒杀库存（**必填**；缺失 → 422「商品活动库存参数缺失」；**normal 类型须 >0** 否则 422「商品「{标题}」秒杀库存须大于0」；"
				+ "normal 落库后 hset Redis 库存（TTL=end+1 天）；特惠不写 Redis）",
				example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object activity_store;

		@Schema(description = "每人限购（**必填 >0 整数**；否则 422「商品「{标题}」限购数量须大于0」）",
				example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object limit_num;

		@Schema(description = "商品图（可选；空白回退目录 pics）", example = "https://cdn.example.com/item.jpg")
		public String item_pic;

		@Schema(description = "排序（可选整数，缺省 0）", example = "0")
		public Object sort;
	}
}
