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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；扫码加购请求（@FlexibleBody Map + query/form 合并后 body 覆盖；**显式 @RequestParam barcode/distributor_id/isShopScreen 非 null 时最终覆写**）。
 * 条码解析：items.barcode 精确（company+distributor）→ items_barcode 扩展表；多行/id 无效 → 422 商品数据异常；无 → 422 商品未找到。
 * 加购核心固定 shop_type=distributor/item_type=normal/num=1/is_checked=true。
 */
@Schema(name = "GoodsScancodeAddcartBody", description = "扫码加购请求（3 键）")
public class GoodsScancodeAddcartBodyDoc {

	@Schema(description = "条码（必填；Number 0/空串 → 嵌入 400 条码不能为空；Number 归一 long 字符串）", example = "6901234567890")
	public Object barcode;

	@Schema(description = "店铺 id（宽松 Long 非法→0；条码按 company+店铺精确匹配）", example = "0")
	public Object distributor_id;

	@Schema(description = "门店大屏标记（原样透传加购核心）", example = "0")
	public Object isShopScreen;
}
