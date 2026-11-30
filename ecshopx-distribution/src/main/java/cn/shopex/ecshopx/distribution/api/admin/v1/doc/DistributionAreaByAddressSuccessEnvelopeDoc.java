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
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；根据地址获取地区信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributorController:684-685）。data 为**企业地图配置（高德/腾讯）正向地理编码第三方原始透传**，形态随供应商而定：
 * 1) 腾讯（{@code forwardTencentPositionRaw}）：整段腾讯 JSON 对象 {status,message,result{location{lat,lng},...}}；
 *    HTTP 空 body/非零 status → 固定错误形态 {status:0,message:"",result:[]}；异常 → []。
 * 2) 高德（{@code forwardAmapGeocodesRaw}）：geocodes 数组（元素为高德 geocode 对象透传，已证 location="lng,lat"）；status≠1/异常 → []。
 * 3) 地址空白（trim 后）/解析失败 → []（空数组）。
 * 已证固定键证据：{@code CompanyMapGeocodeService.geocodeTencentInternal}（result.location.lat/lng）、
 * {@code geocodeAmapInternal}（geocodes[].location）、{@code tencentApiErrorShape}（status/message/result）；其余键为供应商原始透传。
 */
@Schema(name = "DistributionAreaByAddressSuccessEnvelope")
public class DistributionAreaByAddressSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "地理编码原始结果：腾讯对象 / 高德 geocodes 数组 / []（空数组，地址空白或解析失败）",
			oneOf = {
				DistributionAreaByAddressTencentDoc.class,
				DistributionAreaByAddressAmapGeocodesDoc.class,
				DistributionAreaByAddressEmptyArrayDoc.class
			})
	public Object data;

	@Schema(
			name = "DistributionAreaByAddressTencent",
			description = "腾讯地图正向地理编码原始对象（status/message/result 已证；result 其余字段为腾讯透传）")
	public static class DistributionAreaByAddressTencentDoc {

		@Schema(description = "腾讯状态码（0 成功；错误形态固定 0）", example = "0")
		public Integer status;

		@Schema(description = "腾讯状态说明（错误形态固定空串）", example = "query ok")
		public String message;

		@Schema(description = "腾讯地理编码结果（location 已证；其余 address_components 等为腾讯透传；错误形态为 []）")
		public DistributionAreaByAddressTencentResultDoc result;
	}

	@Schema(name = "DistributionAreaByAddressTencentResult")
	public static class DistributionAreaByAddressTencentResultDoc {

		@Schema(description = "坐标（lat/lng 已证）")
		public DistributionAreaByAddressLocationDoc location;
	}

	@Schema(name = "DistributionAreaByAddressLocation")
	public static class DistributionAreaByAddressLocationDoc {

		@Schema(description = "纬度", example = "31.23")
		public Double lat;

		@Schema(description = "经度", example = "121.47")
		public Double lng;
	}

	@Schema(
			name = "DistributionAreaByAddressAmapGeocodes",
			description =
					"高德 geocodes 数组（元素为高德 geocode 对象原始透传；已证键 location=\"lng,lat\"，"
							+ "其余 formatted_address/country/province/city/district/adcode 等为高德定义）。"
							+ "样例：[{\"formatted_address\":\"上海市浦东新区\",\"country\":\"中国\",\"province\":\"上海市\","
							+ "\"city\":\"上海市\",\"district\":\"浦东新区\",\"adcode\":\"310115\",\"location\":\"121.47,31.23\"}]")
	public static class DistributionAreaByAddressAmapGeocodesDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}

	@Schema(
			name = "DistributionAreaByAddressEmptyArray",
			description = "空数组形态：**恒 []**（地址 trim 后空白、供应商解析失败/异常、腾讯 body 为空）")
	public static class DistributionAreaByAddressEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}