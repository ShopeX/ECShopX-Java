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
 * 仅 OpenAPI 文档；更新拼团请求体（PUT /groups/{groupId}，@FlexibleBody Map；query 同名键与 body 等价合并，**body 覆盖 query**）。
 * 证据 PromotionGroupsActivityUpdateService + PromotionGroupsActivityGroupParamValidationService.validateRequestParams
 * + PromotionGroupsRelGoodsWriteService.parseRawItemInputs/normalizeAndValidateItems。
 * company_id 由控制器以 JWT 值覆盖（客户端传值无效）。校验失败均为 BadRequestException → 类级 DINGO_422 嵌入 422（HTTP 200）。
 */
@Schema(name = "PromotionsGroupsUpdateBody")
public class PromotionsGroupsUpdateBodyDoc {

	@Schema(description = "活动名称（**必填**，trim 后 1-10 字；缺失/超长 → 422「活动名称必填, 且必须小于10」；同公司未禁用他活动重名 → 422「活动名称不能相同」）",
			example = "双12拼团", requiredMode = Schema.RequiredMode.REQUIRED)
	public String act_name;

	@Schema(description = "主商品 ID（**必填正整数**；缺失/≤0/非数字 → 422「请选择商品」；进行中改 goods_id → 422「无效商品」；同时是 items 兄弟 SKU 展开锚点）",
			example = "11", requiredMode = Schema.RequiredMode.REQUIRED)
	public Long goods_id;

	@Schema(description = "活动封面 URL（**必填非空**；缺失 → 422「请上传图片」；写多语言表 pics）",
			example = "https://cdn.example.com/cover.jpg", requiredMode = Schema.RequiredMode.REQUIRED)
	public String pics;

	@Schema(description = "活动价（**元**，BigDecimal ≥0.01，转分向下取整；顶层缺失/＜0.01 → 422「销售价必填,且要大于0」。**顶层值仅校验；实际落库价=items（或旧版单行）最小分值**）",
			example = "99.00", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object act_price;

	@Schema(description = "拼团库存（**顶层必填存在性校验**，缺失 → 422「库存必填且≥0」；旧版单行模式还须 ≥0 整数并落库；items 模式下顶层值不落库（库存=items store 求和））",
			example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
	public Long store;

	@Schema(description = "成团人数（**必填** 2-999 整数；否则 422「成团人数2-999」）",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer person_num;

	@Schema(description = "限购数量（**必填** 0-999 整数；否则 422「限购数量0-999」）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer limit_buy_num;

	@Schema(description = "成团时效（小时，**必填** 1-99 整数；否则 422「成团时效1-99」；end-begin 须 ≥ limit_time*3600 否则 422「活动时长须大于成团时效」）",
			example = "24", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer limit_time;

	@Schema(description = "分享描述（**必填非空**；缺失 → 422「分享描述必填」；写多语言表 share_desc）",
			example = "快来拼团", requiredMode = Schema.RequiredMode.REQUIRED)
	public String share_desc;

	@Schema(description = "活动时间（**必填恰 2 元素数组** [begin,end]；否则 422「活动时间必填」。元素：epoch 秒/毫秒（≥1e12 自动 ÷1000）、yyyy-MM-dd（系统时区零点）、"
			+ "yyyy-MM-dd HH:mm:ss（**固定 Asia/Shanghai**）；bool/对象/数组/非法 → 422「活动时间格式不正确」。未开始活动 begin 取 max(begin,now)、须 begin<end）",
			example = "[\"2026-12-10 00:00:00\",\"2026-12-13 00:00:00\"]", requiredMode = Schema.RequiredMode.REQUIRED)
	public List<Object> date;

	@Schema(description = "是否包邮（三态：**键缺省 → true**；null/空白 → false；true/\"true\"/1 → true；false/\"false\"/0 → false；其他 → 422「参数 free_post 布尔值无效」）",
			example = "true")
	public Object free_post;

	@Schema(description = "是否展示开团列表（三态同 free_post；缺省 true；非法 → 422「参数 rig_up 布尔值无效」）",
			example = "true")
	public Object rig_up;

	@Schema(description = "是否成团机器人（三态同 free_post；缺省 true；非法 → 422「参数 robot 布尔值无效」）",
			example = "true")
	public Object robot;

	@Schema(description = "多 SKU 数组（可选；提供则每行 item_id 正整数 + act_price 元 ≥0.01 + store ≥0，行校验文案同顶层；重复 item_id → 422「无效商品」；"
			+ "须为 goods_id 兄弟 SKU、同货品、非赠品、拼团价 ≤ 销售价；**进行中活动 SKU 集合不可变**（增删 → 422「无效商品」，仅可改价/库存）。"
			+ "缺失/非数组 → 旧版单行模式：goods_id+顶层 act_price/store 合成 1 行（item_id 不在兄弟集合时取首个兄弟 SKU））")
	public List<PromotionsGroupsUpdateItemDoc> items;

	@Schema(description = "多语言语言标签（可选；country_code 非空优先，否则请求 locale；决定 act_name/pics/share_desc 多语言写读表后缀）",
			example = "zh-CN")
	public String country_code;

	@Schema(name = "PromotionsGroupsUpdateItem", description = "多 SKU 行（parseRawItemInputs）")
	public static class PromotionsGroupsUpdateItemDoc {

		@Schema(description = "SKU item ID（正整数；缺失/≤0 → 422「请选择商品」；非兄弟 SKU → 422「无效商品」）",
				example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
		public Long item_id;

		@Schema(description = "SKU 拼团价（元，≥0.01，转分向下取整；≤ SKU 销售价否则 422「拼团价不能高于销售价」；有分销员时低于分销店铺价 → 422「拼团价不能高于店铺价,店铺ID：{id}」）",
				example = "99.00", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object act_price;

		@Schema(description = "SKU 拼团库存（≥0 整数；否则 422「库存必填且≥0」）",
				example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
		public Long store;
	}
}