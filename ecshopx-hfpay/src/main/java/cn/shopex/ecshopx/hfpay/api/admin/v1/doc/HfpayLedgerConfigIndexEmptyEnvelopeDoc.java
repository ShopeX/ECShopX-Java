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
import java.util.List;

/**
 * 仅 OpenAPI 文档；汇付获取分账配置空形态信封（标准 ApiResult，**HTTP 200 成功**）。
 * 证据：{@code HfpayLedgerConfigController.index}——getLedgerConfigForIndex 返回 null（公司无 hfpay_ledger_config 行）
 * → {@code ApiResult.ok(Collections.emptyList())}，data 恒 []。
 */
@Schema(name = "HfpayLedgerConfigIndexEmptyEnvelope", description = "分账配置空形态（公司无配置行；data 恒 []）")
public class HfpayLedgerConfigIndexEmptyEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "恒 []（空数组，非 null）", example = "[]")
	public List<Object> data;
}