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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺分账开关成功信封（标准 ApiResult，HfpayEnterapplyController.openSplit）。
 * data 为更新后店铺 API 行（{@code DistributorRowMaps.toApiRow} 73 键，见 HfpayEnterapplyOpenSplitRow）。
 * 副作用（事务）：条件插入 hfpay_enterapply 初始行（is_open="true" 且无行）；distribution_distributor.is_open 更新；
 * afterCommit 异步派发 distributionEditEvent/distributorUpdateEvent；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "HfpayEnterapplyOpenSplitSuccessEnvelope")
public class HfpayEnterapplyOpenSplitSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后店铺行（73 键）")
	public HfpayEnterapplyOpenSplitRowDoc data;
}