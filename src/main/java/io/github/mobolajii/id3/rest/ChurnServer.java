package io.github.mobolajii.id3.rest;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpServer;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.preprocess.BinningDiscretizer;
import io.github.mobolajii.id3.tree.DecisionTreeNode;
import io.github.mobolajii.id3.util.DatasetUtils;
import io.github.mobolajii.id3.util.ID3Utils;

@SuppressWarnings("rawtypes")
public class ChurnServer {

	// the columns the tree is trained with, Exited is the label and not needed for a request
	private static final String[] COLUMNS = { "CreditScore", "Geography", "Gender", "Age", "Tenure", "Balance",
			"NumOfProducts", "HasCrCard", "IsActiveMember", "EstimatedSalary" };

	// small REST service that predicts if a customer churns and shows the path through the tree
	public static void main(String[] args) throws IOException {
		String path = args.length > 0 ? args[0] : "src/main/resources/churn_data.csv";
		int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;

		// the tree is trained once at the start
		BinningDiscretizer binningDiscretizer = new BinningDiscretizer();
		List<CSVAttribute[]> dataset = DatasetUtils.loadChurnDataset(path, binningDiscretizer);
		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 10);

		HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
		server.createContext("/churn", exchange -> {
			try {
				Map<String, String> params = queryToMap(exchange.getRequestURI().getRawQuery());
				CSVAttribute[] customer = buildCustomer(params, binningDiscretizer);
				ArrayList<String> decisionPath = new ArrayList<>();
				String churn = classify(tree, customer, decisionPath);

				String answer = "{\"churn\":\"" + churn + "\",\"path\":[";
				for (int i = 0; i < decisionPath.size(); i++) {
					answer += "\"" + decisionPath.get(i) + "\"";
					if (i < decisionPath.size() - 1) {
						answer += ",";
					}
				}
				answer += "]}";

				byte[] bytes = answer.getBytes(StandardCharsets.UTF_8);
				exchange.getResponseHeaders().set("Content-Type", "application/json");
				exchange.sendResponseHeaders(200, bytes.length);
				try (OutputStream out = exchange.getResponseBody()) {
					out.write(bytes);
				}
			} catch (Exception e) {
				// something is missing or wrong in the request
				byte[] bytes = ("{\"error\":\"" + e.getMessage() + "\"}").getBytes(StandardCharsets.UTF_8);
				exchange.getResponseHeaders().set("Content-Type", "application/json");
				exchange.sendResponseHeaders(400, bytes.length);
				try (OutputStream out = exchange.getResponseBody()) {
					out.write(bytes);
				}
			}
		});
		server.start();
		System.out.println("Server runs on port " + port);
	}

	// builds one customer from the query parameters, the continuous columns are binned like the training data
	private static CSVAttribute[] buildCustomer(Map<String, String> params, BinningDiscretizer binningDiscretizer) {
		CSVAttribute[] customer = new CSVAttribute[11];
		for (int i = 0; i < COLUMNS.length; i++) {
			String value = params.get(COLUMNS[i]);
			if (value == null) {
				throw new IllegalArgumentException("missing parameter: " + COLUMNS[i]);
			}
			if (i == 0 || i == 3 || i == 4 || i == 5 || i == 9) {
				// continuous column -> bin it with the intervals from the training
				customer[i] = new Builder(COLUMNS[i]).catAtt(binningDiscretizer.getBin(Double.parseDouble(value), i));
			} else {
				customer[i] = new Builder(COLUMNS[i]).catAtt(value);
			}
		}
		// the label is not known, the tree does not look at it
		customer[10] = new Builder("Exited").catAtt("0");
		return customer;
	}

	// walks down the tree and remembers the way
	public static String classify(DecisionTreeNode tree, CSVAttribute[] customer, ArrayList<String> decisionPath) {
		DecisionTreeNode currentNode = tree;
		while (!currentNode.isLeaf()) {
			String value = (String) customer[currentNode.getAttIndex()].getValue();
			decisionPath.add(currentNode.getAttribute() + " = " + value);
			DecisionTreeNode next = currentNode.getNext(value);
			// a value the tree has never seen -> stop here
			if (next == null) {
				break;
			}
			currentNode = next;
		}
		return currentNode.getClassification();
	}

	private static Map<String, String> queryToMap(String query) {
		Map<String, String> params = new HashMap<>();
		if (query != null) {
			for (String pair : query.split("&")) {
				String[] keyValue = pair.split("=", 2);
				if (keyValue.length == 2) {
					params.put(keyValue[0], URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8));
				}
			}
		}
		return params;
	}
}
