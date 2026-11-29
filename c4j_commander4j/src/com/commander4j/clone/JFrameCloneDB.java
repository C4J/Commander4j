package com.commander4j.clone;

import java.awt.Desktop;
import java.awt.EventQueue;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.Rectangle;
import java.awt.desktop.QuitStrategy;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.ListModel;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import org.apache.logging.log4j.Logger;

import com.commander4j.app.JVersion;
import com.commander4j.cfg.JDialogSetupPassword;
import com.commander4j.db.JDBControl;
import com.commander4j.db.JDBField;
import com.commander4j.db.JDBStructure;
import com.commander4j.gui.JButton4j;
import com.commander4j.gui.JDesktopPane4j;
import com.commander4j.gui.JLabel4j_status;
import com.commander4j.gui.JLabel4j_std;
import com.commander4j.gui.JList4j;
import com.commander4j.gui.JPanel4j;
import com.commander4j.gui.JProgressBar4j;
import com.commander4j.gui.JScrollPane4j;
import com.commander4j.sys.Common;
import com.commander4j.sys.JHost;
import com.commander4j.util.JUnique;
import com.commander4j.util.JUtility;

/**
 * The JFrameCloneDB class allows a user copy a commander4j schema between two
 * databases which can be different type if required (MS SQL, mySQL or Oracle).
 * The commander4j schema version number needs to be the same revision in the
 * source and destination database. The database schema and program version are
 * updated using the Setup4j program.
 *
 * <p>
 * <img alt="" src="./doc-files/JFrameCloneDB.jpg" >
 *
 */
public class JFrameCloneDB extends JFrame
{

	final Logger logger = org.apache.logging.log4j.LogManager.getLogger(JFrameCloneDB.class);
	private JButton4j jButtonClone;
	private JButton4j jButtonClose;
	private CloneWorker cloneWorker;
	private JDesktopPane4j desktopPane = new JDesktopPane4j();
	private JHost hstFrom = new JHost();
	private JHost hstTo = new JHost();
	private JLabel4j_status labelCommand = new JLabel4j_status("");
	private JList4j<JHost> jListHostFrom;
	private JList4j<JHost> jListHostTo;
	private JPanel4j contentPane;
	private JProgressBar4j progressBar = new JProgressBar4j();
	private JProgressBar4j progressBarTable = new JProgressBar4j();
	private JScrollPane4j jScrollPaneFrom;
	private JScrollPane4j jScrollPaneTo;
	private LinkedList<JHost> hostListFrom = new LinkedList<JHost>();
	private LinkedList<JHost> hostListTo = new LinkedList<JHost>();
	private String currentError = "";
	private String hostIDFrom = "";
	private String hostIDTo = "";
	private String lastError = "";
	private String sessionFrom = JUnique.getUniqueID();
	private String sessionTo = JUnique.getUniqueID();
	private static final long serialVersionUID = 1;
	private static int heightadjustment = 0;
	private static int widthadjustment = 0;

	public static void main(String[] args)
	{
		EventQueue.invokeLater(new Runnable()
		{
			public void run()
			{
				try
				{
					JFrameCloneDB frame = new JFrameCloneDB();
					frame.setVisible(true);
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}
		});
	}

	public JFrameCloneDB()
	{
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(0, 0, 564, 612);
		contentPane = new JPanel4j();
		setContentPane(contentPane);
		contentPane.setLayout(null);
		desktopPane.setBounds(0, 0, 564, 612);
		desktopPane.setBackground(Common.color_app_window);
		contentPane.add(desktopPane);

		Common.sessionID = JUnique.getUniqueID();
		Common.sd.setData(Common.sessionID, "silentExceptions", "No", true);
		JUtility.initLogging("");
		logger.debug("JFrameCloneDB starting...");

		widthadjustment = JUtility.getOSWidthAdjustment();
		heightadjustment = JUtility.getOSHeightAdjustment();

		initGUI();

		setIconImage(Common.imageIconloader.getImageIcon16x16(Common.image_osx_clone4j).getImage());

		GraphicsDevice gd = JUtility.getGraphicsDevice();

		GraphicsConfiguration gc = gd.getDefaultConfiguration();

		Rectangle screenBounds = gc.getBounds();

		setBounds(screenBounds.x + ((screenBounds.width - JFrameCloneDB.this.getWidth()) / 2), screenBounds.y + ((screenBounds.height - JFrameCloneDB.this.getHeight()) / 2), JFrameCloneDB.this.getWidth()+widthadjustment, JFrameCloneDB.this.getHeight()+heightadjustment);


		setVisible(true);

		getHosts();

		if (Common.setupPassword.equals("") == false)
		{
			JDialogSetupPassword u = new JDialogSetupPassword(null, Common.setupPassword);
			if (u.isAuthenticated() == false)
			{
				System.exit(0);
			}
		}

		populateListFrom("");
		populateListTo("");
	}

	private void getHosts()
	{

		hostListFrom.clear();

		hostListTo.clear();

		Common.hostList.clear();

		Common.hostList.loadHosts();


		hostListFrom = Common.hostList.getHosts();

		hostListTo = Common.hostList.getHosts();
	}

	private void populateListFrom(String defaultitem)
	{
		int sel = 0;

		DefaultComboBoxModel<JHost> DefComboBoxMod = new DefaultComboBoxModel<JHost>();

		for (int j = 0; j < hostListFrom.size(); j++)
		{
			DefComboBoxMod.addElement(hostListFrom.get(j));
			if (hostListFrom.get(j).getSiteDescription().equals(defaultitem))
			{
				sel = j;
			}
		}

		ListModel<JHost> jList1Model = DefComboBoxMod;
		jListHostFrom.setModel(jList1Model);
		jListHostFrom.setCellRenderer(Common.renderer_list);
		jListHostFrom.setSelectedIndex(sel);
		jListHostFrom.requestFocus();
		jListHostFrom.repaint();
	}

	private void populateListTo(String defaultitem)
	{
		int sel = 0;

		DefaultComboBoxModel<JHost> DefComboBoxMod = new DefaultComboBoxModel<JHost>();

		for (int j = 0; j < hostListTo.size(); j++)
		{
			DefComboBoxMod.addElement(hostListTo.get(j));
			if (hostListTo.get(j).getSiteDescription().equals(defaultitem))
			{
				sel = j;
			}
		}

		ListModel<JHost> jList1Model = DefComboBoxMod;
		jListHostTo.setModel(jList1Model);
		jListHostTo.setCellRenderer(Common.renderer_list);
		jListHostTo.setSelectedIndex(sel);
		jListHostTo.requestFocus();
		jListHostTo.repaint();
	}

	private void getHostDataFrom()
	{
		int j = jListHostFrom.getSelectedIndex();
		if (j >= 0)
		{
			hstFrom = new JHost();
			hstFrom = (JHost) jListHostFrom.getModel().getElementAt(j);
			hostIDFrom = hstFrom.getSiteNumber();

		}
		else
		{

		}
		enableClone();
	}

	/**
	 * Status text for the short steps that still run on the event dispatch
	 * thread (before the worker starts). The worker reports through
	 * publish()/process() instead.
	 */
	private void setStatusBarText(String tzt)
	{
		labelCommand.setText(tzt);
		labelCommand.paintImmediately(labelCommand.getVisibleRect());
	}

	private void setCloneRunning(boolean running)
	{
		jListHostFrom.setEnabled(running == false);
		jListHostTo.setEnabled(running == false);

		if (running)
		{
			jButtonClone.setEnabled(false);
		}
		else
		{
			enableClone();
		}
	}

	private void closeRequested()
	{
		if ((cloneWorker != null) && (cloneWorker.isDone() == false))
		{
			JUtility.errorBeep();
			int dialogResult = JOptionPane.showConfirmDialog(JFrameCloneDB.this, "A clone is still running.\n\nAbandon it and close ?\n\nThe destination database will be left incomplete !", "Warning", JOptionPane.YES_NO_OPTION, 0, Common.icon_confirm_16x16);

			if (dialogResult != JOptionPane.YES_OPTION)
			{
				return;
			}
			logger.debug("JFrameCloneDB closed - running clone abandoned");
		}
		else
		{
			logger.debug("JFrameCloneDB closed");
		}
		System.exit(0);
	}

	/**
	 * Runs on the event dispatch thread : confirmation, host validation and the
	 * two connects (JHost.connect reports a failure with a dialog, so it stays
	 * here). The copy itself is handed to CloneWorker so that Swing remains
	 * free to repaint the window while millions of rows are copied.
	 */
	private void startClone()
	{
		JUtility.errorBeep();
		int dialogResult = JOptionPane.showConfirmDialog(JFrameCloneDB.this, "Replace the contents of destination database\n\n"+hstTo.getSiteDescription()+"\n\nwith source database\n\n"+hstFrom.getSiteDescription()+" ?\n\nData in "+hstTo.getSiteDescription()+" will be erased !", "Warning", JOptionPane.YES_NO_OPTION, 0, Common.icon_confirm_16x16);

		if (dialogResult != JOptionPane.YES_OPTION)
		{
			return;
		}

		// Source & Destination must be different Hosts//
		setStatusBarText("Validating selected hosts");
		if (hostIDFrom.equals(hostIDTo))
		{
			labelCommand.setText("Cannot clone to self.");
			return;
		}

		// Check we can connect to Source //
		setStatusBarText("Connecting to source...");
		if (hstFrom.connect(sessionFrom, hostIDFrom) == false)
		{
			labelCommand.setText("Cannot connect to source.");
			hstFrom.disconnectAll();
			hstTo.disconnectAll();
			return;
		}

		// Check we can connect to Destination //
		setStatusBarText("Connecting to destination...");
		if (hstTo.connect(sessionTo, hostIDTo) == false)
		{
			labelCommand.setText("Cannot connect to destination.");
			hstFrom.disconnectAll();
			hstTo.disconnectAll();
			return;
		}

		setCloneRunning(true);
		cloneWorker = new CloneWorker(hstFrom, hstTo, hostIDFrom, hostIDTo);
		cloneWorker.execute();
	}

	/**
	 * Copies every table from the source to the destination on a background
	 * thread. The two session connections are used by this thread only.
	 * <p>
	 * Screen updates go through publish() : a String is status bar text, an
	 * Integer is the overall (table count) progress bar value and a
	 * TablePercent is the current table's progress bar value. Swing coalesces them, so the copy loop
	 * never waits for the screen.
	 */
	/** publish() chunk : percentage copied of the current table. */
	private static final class TablePercent
	{
		final int value;

		TablePercent(int value)
		{
			this.value = value;
		}
	}

	private class CloneWorker extends SwingWorker<String, Object>
	{
		private final JHost from;
		private final JHost to;
		private final String idFrom;
		private final String idTo;
		private int problems = 0;
		private String lastProblem = "";

		CloneWorker(JHost from, JHost to, String idFrom, String idTo)
		{
			this.from = from;
			this.to = to;
			this.idFrom = idFrom;
			this.idTo = idTo;
		}

		@Override
		protected String doInBackground() throws Exception
		{
			try
			{
				return copyDatabase();
			}
			finally
			{
				from.disconnectAll();
				to.disconnectAll();
			}
		}

		private void problem(String message)
		{
			problems++;
			lastProblem = message;
		}

		private String copyDatabase()
		{
			// Check Application Schema Versions are the
			// same in Source and Destination //
			publish("Checking schema versions...");
			JDBControl ctrl = new JDBControl(idFrom, sessionFrom);
			String schemaFrom = ctrl.getKeyValue("SCHEMA VERSION");
			ctrl = new JDBControl(idTo, sessionTo);
			String schemaTo = ctrl.getKeyValue("SCHEMA VERSION");

			if (schemaFrom.equals(schemaTo) == false)
			{
				return "Schema version mismatch " + String.valueOf(schemaFrom) + "/" + String.valueOf(schemaTo);
			}

			publish("Getting source table names...");
			JDBStructure strucFrom = new JDBStructure(idFrom, sessionFrom);
			LinkedList<String> tablesFrom = strucFrom.getTableNames();
			final int tableCountFrom = tablesFrom.size();

			EventQueue.invokeLater(new Runnable()
			{
				public void run()
				{
					progressBar.setMinimum(1);
					progressBar.setMaximum(tableCountFrom);
				}
			});

			publish("Getting destination table names...");
			JDBStructure strucTo = new JDBStructure(idTo, sessionTo);
			LinkedList<String> tablesTo = strucTo.getTableNames();
			int tableCountTo = tablesTo.size();

			if (tableCountFrom != tableCountTo)
			{
				return "Number of tables mismatch " + String.valueOf(tableCountFrom) + "/" + String.valueOf(tableCountTo);
			}

			String table = "";
			for (int tf = 0; tf < tableCountFrom; tf++)
			{
				table = tablesFrom.get(tf);
				publish(Integer.valueOf(tf + 1));
				publish(new TablePercent(0));

				if (tablesTo.contains(table) == false)
				{
					logger.error("Table " + table + " does not exist in destination");
					problem("Table " + table + " does not exist in destination");
					continue;
				}

				// GET FIELDS FOR CURRENT TABLE
				publish("Getting field names for " + table);
				LinkedList<JDBField> fieldNames = strucFrom.getFieldNames(table);

				// CREATE INSERT STATEMENT FOR TARGET DATABASE //
				publish("Generating insert SQL for " + table);
				String insertTable = "insert into " + table;
				String insertFields = "";
				String insertPlaceMarkers = "";
				String comma = "";

				for (int temp = 0; temp < fieldNames.size(); temp++)
				{
					if (temp == 0)
					{
						comma = "";
					}
					else
					{
						comma = ",";
					}
					insertFields = insertFields + comma + fieldNames.get(temp).getfieldName();
					insertPlaceMarkers = insertPlaceMarkers + comma + "?";
				}

				String insertStatement = insertTable + " (" + insertFields + ") values (" + insertPlaceMarkers + ")";

				// SELECT ALL SOURCE RECORDS //
				publish("Copying table " + table);
				long recordsCopied = 0;
				long rowsRead = 0;
				long rowsTotal = 0;
				long nextPercentAt = Long.MAX_VALUE;
				int percent = 0;
				long lastRowStatus = System.nanoTime();
				int autocommit = 0;
				try
				{
					from.getConnection(sessionFrom).setAutoCommit(false);
					to.getConnection(sessionTo).setAutoCommit(false);
					PreparedStatement truncateData = to.getConnection(sessionTo).prepareStatement("truncate table " + table);
					PreparedStatement destinationData = to.getConnection(sessionTo).prepareStatement(insertStatement);
					PreparedStatement sourceData = from.getConnection(sessionFrom).prepareStatement("select * from " + table);
					sourceData.setFetchDirection(ResultSet.FETCH_FORWARD);
					destinationData.setFetchDirection(ResultSet.FETCH_FORWARD);
					sourceData.setFetchSize(1);
					destinationData.setFetchSize(1);
					truncateData.setFetchSize(1);
					// Row count for the table progress bar. If it cannot be read
					// the copy still runs, the bar just stays empty until the end
					try (PreparedStatement countData = from.getConnection(sessionFrom).prepareStatement("select count(*) from " + table); ResultSet countResultset = countData.executeQuery())
					{
						if (countResultset.next())
						{
							rowsTotal = countResultset.getLong(1);
						}
					}
					catch (SQLException e)
					{
						logger.debug("Row count unavailable for " + table + " [" + e.getMessage() + "]");
					}

					if (rowsTotal > 0)
					{
						// first row number at which the bar moves to 1 %
						nextPercentAt = (rowsTotal + 99) / 100;
					}

					ResultSet sourceResultset = sourceData.executeQuery();

					truncateData.execute();
					truncateData.close();
					truncateData = null;

					while (sourceResultset.next())
					{
						// Table progress bar : one comparison per row, the screen is
						// only told when the whole percentage changes
						rowsRead++;
						if (rowsRead >= nextPercentAt)
						{
							percent = (int) Math.min(100, (rowsRead * 100) / rowsTotal);
							publish(new TablePercent(percent));
							nextPercentAt = (percent >= 100) ? Long.MAX_VALUE : ((rowsTotal * (percent + 1)) + 99) / 100;
						}

						for (int fldfrom = 0; fldfrom < fieldNames.size(); fldfrom++)
						{
							JDBField field = fieldNames.get(fldfrom);
							if (field.getfieldType().toLowerCase().equals("varchar"))
							{
								String value;
								value = JUtility.replaceNullStringwithBlank(sourceResultset.getString(field.getfieldName()));
								destinationData.setString(fldfrom + 1, value);

							}
							if (field.getfieldType().toLowerCase().equals("nvarchar"))
							{
								String value;
								value = JUtility.replaceNullStringwithBlank(sourceResultset.getString(field.getfieldName()));
								destinationData.setString(fldfrom + 1, value);

							}
							if ((field.getfieldType().toLowerCase().equals("decimal unsigned")) | (field.getfieldType().toLowerCase().equals("decimal")) | (field.getfieldType().toLowerCase().equals("numeric")) | (field.getfieldType().toLowerCase().equals("float")))
							{
								BigDecimal value;
								value = sourceResultset.getBigDecimal(field.getfieldName());
								destinationData.setBigDecimal(fldfrom + 1, value);

							}
							if (field.getfieldType().toLowerCase().equals("datetime"))
							{
								Timestamp value;
								value = sourceResultset.getTimestamp(field.getfieldName());
								destinationData.setTimestamp(fldfrom + 1, value);

							}
							if (field.getfieldType().toLowerCase().equals("timestamp"))
							{
								Timestamp value;
								value = sourceResultset.getTimestamp(field.getfieldName());
								destinationData.setTimestamp(fldfrom + 1, value);

							}
							if ((field.getfieldType().toLowerCase().equals("int")) | (field.getfieldType().toLowerCase().equals("bigint")))
							{
								Integer value;
								value = sourceResultset.getInt(field.getfieldName());
								destinationData.setInt(fldfrom + 1, value);

							}
							field = null;
						}
						try
						{
							destinationData.execute();
							to.getConnection(sessionTo).commit();
							destinationData.clearParameters();
							recordsCopied++;
							autocommit ++;
							if (autocommit == 1000)
							{
								autocommit = 0;
								to.getConnection(sessionTo).commit();

								// Row count on the status bar, at most
								// twice a second
								long now = System.nanoTime();
								if ((now - lastRowStatus) >= 500000000L)
								{
									lastRowStatus = now;
									publish("Copying table " + table + " (" + String.valueOf(recordsCopied) + " rows)");
								}
							}

						}
						catch (Exception ex)
						{

							currentError = table + " " + ex.getMessage();
							problem(currentError);
							if (currentError.equals(lastError) == false)
							{
								publish(currentError);
								logger.debug(currentError);
								lastError = currentError;
							}
						}
					}

					sourceResultset.close();
					sourceResultset = null;
					destinationData.close();
					to.getConnection(sessionTo).commit();
					destinationData = null;
					sourceData.close();
					sourceData = null;

					publish(new TablePercent(100));
					publish("Copying complete");

				}
				catch (SQLException e)
				{
					logger.error("Error reading " + table + " [" + e.getMessage() + "]");
					problem("Error reading " + table + " [" + e.getMessage() + "]");
					publish("Error reading " + table + " [" + e.getMessage() + "]");
				}
			}

			if (problems > 0)
			{
				return "Copying complete with " + String.valueOf(problems) + " error(s), last : " + lastProblem;
			}

			return "Copying complete";
		}

		@Override
		protected void process(List<Object> chunks)
		{
			String text = null;
			int value = -1;
			int tableValue = -1;

			for (Object chunk : chunks)
			{
				if (chunk instanceof TablePercent)
				{
					tableValue = ((TablePercent) chunk).value;
				}
				else if (chunk instanceof Integer)
				{
					value = ((Integer) chunk).intValue();
				}
				else
				{
					text = String.valueOf(chunk);
				}
			}

			if (tableValue >= 0)
			{
				progressBarTable.setValue(tableValue);
			}

			if (value >= 0)
			{
				progressBar.setValue(value);
			}

			// done() owns the final message - a late chunk must not replace it
			if ((text != null) && (isDone() == false))
			{
				labelCommand.setText(text);
			}
		}

		@Override
		protected void done()
		{
			String message;

			try
			{
				message = get();
			}
			catch (ExecutionException e)
			{
				logger.error("Clone failed", e.getCause());
				message = "Clone failed [" + String.valueOf(e.getCause()) + "]";
			}
			catch (Exception e)
			{
				logger.error("Clone interrupted", e);
				message = "Clone interrupted";
			}

			labelCommand.setText(message);
			setCloneRunning(false);
		}
	}

	private void getHostDataTo()
	{
		int j = jListHostTo.getSelectedIndex();
		if (j >= 0)
		{
			hstTo = new JHost();
			hstTo = (JHost) jListHostTo.getModel().getElementAt(j);
			hostIDTo = hstTo.getSiteNumber();

		}
		else
		{

		}
		enableClone();
	}

	private void enableClone()
	{
		if (hostIDFrom.equals(hostIDTo) == false)
		{
			jButtonClone.setEnabled(true);
		}
		else
		{
			jButtonClone.setEnabled(false);
		}
	}

	private void initGUI()
	{
		try
		{
			// Closing is routed through closeRequested() so a running clone
			// is not abandoned without asking
			setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
			addWindowListener(new WindowAdapter()
			{
				public void windowClosing(WindowEvent evt)
				{
					closeRequested();
				}
			});

			// macOS Cmd+Q : close the window (and so ask) instead of exiting the
			// JVM directly
			if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.APP_QUIT_STRATEGY))
			{
				Desktop.getDesktop().setQuitStrategy(QuitStrategy.CLOSE_ALL_WINDOWS);
			}

			this.setTitle("Database Clone " + JVersion.getProgramVersion());
			desktopPane.setLayout(null);

			jScrollPaneFrom = new JScrollPane4j(JScrollPane4j.List);
			desktopPane.add(jScrollPaneFrom);
			jScrollPaneFrom.setBounds(5, 20, 258, 410);

			ListModel<JHost> jListHostsModelFrom = new DefaultComboBoxModel<JHost>();
			jListHostFrom = new JList4j<JHost>();
			jScrollPaneFrom.setViewportView(jListHostFrom);
			jListHostFrom.setModel(jListHostsModelFrom);
			jListHostFrom.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			jListHostFrom.addListSelectionListener(new ListSelectionListener()
			{
				public void valueChanged(ListSelectionEvent evt)
				{
					getHostDataFrom();
				}
			});

			jScrollPaneTo = new JScrollPane4j(JScrollPane4j.List);
			desktopPane.add(jScrollPaneTo);
			jScrollPaneTo.setBounds(280, 20, 258, 410);

			ListModel<JHost> jListHostsModelTo = new DefaultComboBoxModel<JHost>();
			jListHostTo = new JList4j<JHost>();
			jScrollPaneTo.setViewportView(jListHostTo);
			jListHostTo.setModel(jListHostsModelTo);
			jListHostTo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			jListHostTo.addListSelectionListener(new ListSelectionListener()
			{
				public void valueChanged(ListSelectionEvent evt)
				{
					getHostDataTo();
				}
			});

			jButtonClone = new JButton4j(Common.icon_clone_16x16);
			desktopPane.add(jButtonClone);
			jButtonClone.setText("Clone Database");
			jButtonClone.setBounds(102, 435, 160, 32);
			jButtonClone.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					startClone();
				}
			});

			jButtonClose = new JButton4j(Common.icon_close_16x16);
			desktopPane.add(jButtonClose);
			jButtonClose.setText("Close");
			jButtonClose.setBounds(279, 435, 160, 32);
			jButtonClose.addActionListener(new ActionListener()
			{
				public void actionPerformed(ActionEvent evt)
				{
					closeRequested();
				}
			});

			progressBar.setBounds(5, 475, 530, 25);
			desktopPane.add(progressBar);

			// Progress through the table currently being copied (0 - 100 %)
			progressBarTable.setMinimum(0);
			progressBarTable.setMaximum(100);
			progressBarTable.setBounds(5, 505, 530, 25);
			desktopPane.add(progressBarTable);

			labelCommand.setBounds(5, 535, 530, 25);
			desktopPane.add(labelCommand);

			JLabel4j_std label4j_std = new JLabel4j_std();
			label4j_std.setText("Source");
			label4j_std.setHorizontalTextPosition(SwingConstants.LEFT);
			label4j_std.setHorizontalAlignment(SwingConstants.CENTER);
			label4j_std.setBounds(5, 0, 258, 21);
			desktopPane.add(label4j_std);

			JLabel4j_std label4j_std_1 = new JLabel4j_std();
			label4j_std_1.setText("Destination");
			label4j_std_1.setHorizontalTextPosition(SwingConstants.LEFT);
			label4j_std_1.setHorizontalAlignment(SwingConstants.CENTER);
			label4j_std_1.setBounds(280, 0, 248, 21);
			desktopPane.add(label4j_std_1);

		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
}
