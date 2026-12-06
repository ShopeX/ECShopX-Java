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

/**
 * 仅 OpenAPI 文档；H5 加购业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（证据文件:符号）：
 * 提交的购物车数据有误（CartController/WxappH5CartAddService.validateAddCartParams：shop_type 空白）；
 * 提交的商品数据错误（addCart：无 item_id 且无 items）；
 * 购物车商品类型不能混合（ensureShopTypeSupported：非 distributor/drug/pointsmall）；
 * 该商品不可购买（validateAddCartParams：drug+fastbuy）；
 * 请选择组合商品（WxappCartParamMergeSupport：package 无 items_id）；
 * 请选择组合商品子商品 / 组合商品不存在 / 组合商品信息错误 / 需要规定会员才允许购买 / 商品不存在 / 库存不足
 * （WxappH5PackageCartSupport.assertPackageAddParams 链）；
 * 商品未上架（assertSellable）；无效商品 / 药品清单只支持处方药（pointsmall 分支）；
 * 超出药品单次最大可购买数量,最大可购买:N个（assertMedicineMaxIfNeeded）；
 * 当前店铺已失效（checkItemParamsForShopType）；仅限特定会员购买 / 活动商品出错（CartMemberpreferenceValidationService）；
 * 超出限购数量（assertLimitedBuyOnAdd/assertLimitedTimeSaleOnAdd）；
 * 活动已结束或商品活动已变更 / 超出活动限购数量（checkCartInfoPromotionForShopType，isCheckout=true 恒走）；
 * 未查询到更新数据（persistCart 更新 0 行）；购物车数据序列化失败（setFastBuyCart）；
 * 购物车商品类型不能混合（列表回读 assertShopTypeSupportedForList）。
 */
@Schema(
		name = "OrdersFrontCartAddBizFailEnvelope",
		description = "加购业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontCartAddBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCartAddBizFailDataDoc data;

	@Schema(name = "OrdersFrontCartAddBizFailData")
	public static class OrdersFrontCartAddBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "库存不足")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}