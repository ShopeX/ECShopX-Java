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
 * 仅 OpenAPI 文档；汇付提现设置保存成功行（{@code HfpayWithdrawSetSaveService.toSnakeColumnMap} 6 键）。
 * 证据：save 更新/插入后重查返回 toSnakeColumnMap——**distributor_money 为存储分字符串**（与读取端点 toSnakeColumnMapForRead 的元字符串不同）；
 * created_at/updated_at 嵌套 {date:"yyyy-MM-dd HH:mm:ss.000000",timezone_type:3,timezone:"PRC"}（null 保留；结构复用 HfpayWithdrawSetDateTime）。
 */
@Schema(name = "HfpayWithdrawSetSaveRow", description = "保存后提现设置行（6 键；distributor_money 分字符串；时间嵌套对象）")
public class HfpayWithdrawSetSaveRowDoc {

	@Schema(description = "提现设置 ID", example = "1")
	public Long hfpay_withdraw_set_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "提现方式（整数）", example = "1")
	public Integer withdraw_method;

	@Schema(description = "店铺账号提现金额（**存储分字符串**；读取端点为元字符串）", example = "10000")
	public String distributor_money;

	@Schema(description = "创建时间（嵌套对象；null 保留）", nullable = true)
	public HfpayWithdrawSetGetRowDoc.HfpayWithdrawSetDateTimeDoc created_at;

	@Schema(description = "更新时间（嵌套对象；null 保留）", nullable = true)
	public HfpayWithdrawSetGetRowDoc.HfpayWithdrawSetDateTimeDoc updated_at;
}