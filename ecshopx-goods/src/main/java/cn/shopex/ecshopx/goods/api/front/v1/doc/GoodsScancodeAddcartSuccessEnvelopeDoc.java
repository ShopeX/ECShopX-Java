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
 * 仅 OpenAPI 文档；扫码加购成功信封（标准 ApiResult）。WxappScanCodeAddCartService.execute：
 * userId≤0 → {item_id:解析SKU}（不落购物车）；登录 → 加购核心（副作用 INSERT/UPDATE wxapp distributor cart），cart_id 非空 → status true。
 * 失败（嵌入 422）：商品数据异常/商品未找到/提交的商品数据错误/当前店铺已失效/提交的用户信息有误/提交购物车数据有误/数量不能少于起订量/商品不存在/商品未上架/库存不足/超出药品单次最大可购买数量；barcode 空 → 嵌入 400 条码不能为空。
 */
@Schema(name = "GoodsScancodeAddcartSuccessEnvelope")
public class GoodsScancodeAddcartSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "三形态：未登录 {item_id}；登录成功 {status:true,msg:加入购物车成功}；核心无 cart_id {status:false,msg:加入购物车失败}",
			example = "{\"status\":true,\"msg\":\"加入购物车成功\"}")
	public java.util.Map<String, Object> data;
}
