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
 * 仅 OpenAPI 文档；保存分账配置成功信封（标准 ApiResult，HfpayLedgerConfigController.save）。
 * data 为保存后分账配置行（toColumnMap 10 键，rate 存储整数，见 HfpayLedgerConfigSaveRow）。
 * 副作用：hfpay_ledger_config insert（新行）或 update（已有行/客户端传 ID；updated_at 刷新）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "HfpayLedgerConfigSaveSuccessEnvelope")
public class HfpayLedgerConfigSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后分账配置行（10 键）")
	public HfpayLedgerConfigSaveRowDoc data;
}