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
 * 仅 OpenAPI 文档；汇付提现设置保存成功信封（标准 ApiResult，HfpayWithdrawSetController.save）。
 * data 为保存后提现设置行（toSnakeColumnMap 6 键，distributor_money 分字符串，见 HfpayWithdrawSetSaveRow）。
 * 副作用：hfpay_withdraw_set insert（新行）或 update（已有行；updated_at 刷新）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "HfpayWithdrawSetSaveSuccessEnvelope")
public class HfpayWithdrawSetSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后提现设置行（6 键）")
	public HfpayWithdrawSetSaveRowDoc data;
}