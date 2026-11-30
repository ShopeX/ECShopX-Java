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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺详情 platform_setting 段（OrderValidityPlatformSettingReadService.readOrderValidityPlatformSetting）。
 * 恒 9 固定键（DEFAULTS，Redis order_validity_setting 有值时覆盖对应键）：订单/售后时效与开关。
 */
@Schema(name = "DistributionDistributorInfoPlatformSetting", description = "平台订单时效设置（恒 9 键）")
public class DistributionDistributorInfoPlatformSettingDoc {

	@Schema(description = "订单完成时间（天，默认 7）", example = "7")
	public Integer order_finish_time;

	@Schema(description = "订单取消时间（分钟，默认 15）", example = "15")
	public Integer order_cancel_time;

	@Schema(description = "未支付订单小程序通知（默认 0）", example = "0")
	public Integer notpay_order_wxapp_notice;

	@Schema(description = "最迟售后时间（默认 0）", example = "0")
	public Integer latest_aftersale_time;

	@Schema(description = "售后关闭时间（天，默认 7）", example = "7")
	public Integer aftersale_close_time;

	@Schema(description = "自动驳回时间（默认 0）", example = "0")
	public Integer auto_refuse_time;

	@Schema(description = "自动售后（默认 false）", example = "false")
	public Boolean auto_aftersales;

	@Schema(description = "线下售后（默认 false）", example = "false")
	public Boolean offline_aftersales;

	@Schema(description = "是否退运费（默认 0）", example = "0")
	public Integer is_refund_freight;
}