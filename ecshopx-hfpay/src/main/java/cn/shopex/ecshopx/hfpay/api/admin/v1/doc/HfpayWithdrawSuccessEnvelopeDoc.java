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
 * 仅 OpenAPI 文档；汇付提现成功信封（标准 ApiResult，HfpayCashRecordController.withdraw）。
 * data 为新建提现记录行（19 键，见 HfpayWithdrawRow）。
 * 副作用：hfpay_cash_record insert（cash_status=0）；同步汇付 qry001 余额查询；
 * 持久化后派发 EVENT_HFPAY_DISTRIBUTOR_WITHDRAW 异步事件（entities={hfpay_cash_record_id,company_id,distributor_id,trans_amt}，
 * eventDefaults；后续汇付提现处理与状态回填）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "HfpayWithdrawSuccessEnvelope")
public class HfpayWithdrawSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建提现记录行（19 键）")
	public HfpayWithdrawRowDoc data;
}