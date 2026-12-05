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

package cn.shopex.ecshopx.hfpay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存经销员入驻成功信封（标准 ApiResult）。INSERT 或 UPDATE hfpay_enterapply 后回读 columnNamesData 72 键。
 * 失败（嵌入 422）：请勿重复申请/未查询到更新数据/用户姓名必填/身份证号必填/手机号必填/银行卡号必填/保存数据失败/汇付 resp_desc 原文/支付配置缺失类。
 * 副作用：写库 + 汇付 user01 第三方开户 + Redis hfpay_order_id 日序号。类级 @FrontAuth。
 */
@Schema(name = "HfpayDealerApplysaveSuccessEnvelope")
public class HfpayDealerApplysaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后回读行（72 列键）")
	public HfpayFrontEnterapplyRowDoc data;
}
