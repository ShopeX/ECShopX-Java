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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 加购请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价，FlexibleBodyMethodArgumentResolver）。
 * 证据：CartController.addCart → WxappCartParamMergeSupport.applyAuthAndCartDefaults →
 * WxappH5CartAddService.addCart / WxappH5CartAddSupport / WxappCartAddPortImpl。
 * company_id/user_id/wxa_appid/wxapp_appid 由 JWT claims **强制覆写**（body 传值无效）；
 * shop_type 必填（空白被控制器移除 → 422「提交的购物车数据有误」；仅 distributor/drug/pointsmall）。
 * 单品：item_id>0；批量：items 数组（无顶层 item_id 时）；两者皆无 → 422「提交的商品数据错误」。
 */
@Schema(name = "OrdersFrontCartAddBody", description = "加购入参（query/body 等价合并，body 优先；鉴权键 claims 覆写）")
public class OrdersFrontCartAddBodyDoc {

	@Schema(description = "店铺类型（**必填**；distributor/drug/pointsmall，其他 → 嵌入 422 购物车商品类型不能混合；drug+fastbuy → 该商品不可购买）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "distributor",
			allowableValues = {"distributor", "drug", "pointsmall"})
	public String shop_type;

	@Schema(description = "SKU ID（单品加购必填 >0；非法 → 嵌入 400；与 items 二选一）", example = "1001")
	public Long item_id;

	@Schema(description = "购买数量（单品必填整数；isAccumulate=true 时与已有行累加；0 且已有行 → 删除该行返回 {status:true}；0 无已有行 → 嵌入 400；负数同 400）", example = "2")
	public Integer num;

	@Schema(description = "批量加购行数组（无顶层 item_id 时生效；每行 item_id 必填 >0、num 必填整数；company_id 行级可覆写；逐行走单品流程，结果数组）")
	public List<OrdersFrontCartAddItemDoc> items;

	@Schema(description = "店铺 ID（缺省回退 distributor_id（非空非 0）；否则 0=平台）", example = "9")
	public Object shop_id;

	@Schema(description = "店铺 ID 回退键（仅 shop_id 空/0 时读取）", example = "9")
	public Object distributor_id;

	@Schema(description = "购物车类型（缺省归一 cart；fastbuy=立即购买（Redis 600s，不落库）；其他值归一 cart）", example = "cart",
			allowableValues = {"cart", "fastbuy"})
	public String cart_type;

	@Schema(description = "活动类型（缺省 normal；package=组合商品，须带 items_id）", example = "normal")
	public String activity_type;

	@Schema(description = "活动 ID（宽松 Long；>0 参与行匹配/落库）", example = "0")
	public Object activity_id;

	@Schema(description = "组合商品子 SKU ID（package 必填；数组或 JSON 数组字符串（非法 JSON → 嵌入 400 参数非法）或逗号串；空 → 422 请选择组合商品）", example = "[1002,1003]")
	public Object items_id;

	@Schema(description = "数量累加开关（缺省 true=与已有行数量累加；Boolean false 或字符串 \"false\" → 覆盖数量）", example = "true")
	public Object isAccumulate;

	@Schema(description = "跨境标记（缺省 0；整数或整数串，非法 → 嵌入 400 参数非法；透传列表 iscrossborder）", example = "0")
	public Object iscrossborder;

	@Schema(description = "大屏标记（缺省 0；整数或整数串，非法 → 嵌入 400 参数非法；透传列表 isShopScreen）", example = "0")
	public Object isShopScreen;

	@Schema(name = "OrdersFrontCartAddItem", description = "批量加购行（item_id/num 必填；company_id 可选覆写）")
	public static class OrdersFrontCartAddItemDoc {

		@Schema(description = "SKU ID（必填 >0；非法 → 嵌入 400）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
		public Object item_id;

		@Schema(description = "数量（必填整数；非数字 → 嵌入 400）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
		public Object num;

		@Schema(description = "公司 ID（可选；非 null 时覆写该行的 claims company_id）", example = "38")
		public Object company_id;
	}
}