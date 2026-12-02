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
 * 仅 OpenAPI 文档；企业个体户开户成功信封（标准 ApiResult，HfpayEnterapplyController.hfKaiHu）。
 * data 为开户后入驻行（columnNamesData 72 列键，见 HfpayEnterapplyHfKaiHuRow）。
 * 副作用：同步第三方汇付开户调用（apply_type=1 → corp01 企业；2 → solo01 个体户；3 → bind01 绑卡，card_num=bank_acct_num、card_type 缺省 1）；
 * DB 更新 hfpay_enterapply（hf_order_id/hf_order_date/hf_apply_id；C00001/C00002 → status=2；C00000 → user_cust_id/acct_id/status=3）；
 * 证书文件 MD5 差异时本地同步写入；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "HfpayEnterapplyHfKaiHuSuccessEnvelope")
public class HfpayEnterapplyHfKaiHuSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "开户后入驻行（72 列键）")
	public HfpayEnterapplyHfKaiHuRowDoc data;
}